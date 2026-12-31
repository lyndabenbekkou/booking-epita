# booking-epita

Sécurisation d'une application web de réservation (Spring Boot) fournie volontairement vulnérable, dans le cadre d'un cours de développement sécurisé à l'EPITA, puis mise en place d'un pipeline d'analyse de sécurité dans GitHub Actions.

## Objectif

Corriger les failles d'une application existante sans la réécrire, et automatiser la détection des nouvelles failles à chaque pull request.

## Corrections réalisées

| Etape | Correction | Où |
|---|---|---|
| 1 | HTTPS sur le port 8443 (bundle SSL PEM) | `application.yaml` |
| 2 | Jeton CSRF dans le formulaire de réservation | `templates/booking.html` |
| 3 | Comptes `admin` et `guest`, mots de passe hachés en bcrypt | `SecurityConfiguration.java` |
| 4 | Contrôle d'accès : `/dashboard` réservé au rôle ADMIN, formulaire de connexion | `SecurityConfiguration.java` |
| 5 | Cookie de session `SameSite=Strict` | `application.yaml` |
| 6 | Masquage du numéro de carte à l'affichage | `CreditCardConverter.java` |
| 7 | Chiffrement du numéro de carte en base (AES-GCM, IV aléatoire) | `CryptographyHelper.java` |

## Pipeline de sécurité

- `.github/workflows/security.yml` (lancement manuel) : OSV-Scanner sur les dépendances et Semgrep sur le code, résultats envoyés en SARIF dans l'onglet Security de GitHub.
- `.github/workflows/pr-security.yml` (à chaque pull request) : analyse différentielle, seules les nouvelles failles introduites par la PR sont remontées.
- `.semgrep/` : règle Semgrep écrite pour ce projet (taint mode), qui suit un `@RequestParam` jusqu'à `String.format` (XSS, CWE-79).
- `VulnerableController.java` contient volontairement une XSS, pour vérifier que Semgrep la signale. La [pull request 1](https://github.com/lyndabenbekkou/booking-epita/pull/1) a servi à tester le pipeline avec une dépendance vulnérable (`xerces 2.3.0`), retirée depuis.

## Technologies

Java 25, Spring Boot 4, Spring Security, Thymeleaf, JPA, H2, Gradle, GitHub Actions, OSV-Scanner, Semgrep.

## Installation et utilisation

Prérequis : JDK 25 et [mkcert](https://github.com/FiloSottile/mkcert) pour le certificat local.

```bash
git clone https://github.com/lyndabenbekkou/booking-epita.git
cd booking-epita

# certificat TLS local (non versionné)
mkdir -p tls
mkcert -install
mkcert -cert-file tls/localhost-cert.pem -key-file tls/localhost-key.pem localhost
cp "$(mkcert -CAROOT)/rootCA.pem" tls/rootCA.pem

# clé AES de 16, 24 ou 32 caractères pour chiffrer les numéros de carte
export CARD_ENCRYPTION_KEY="une-cle-de-32-caracteres-exactem"

./gradlew bootRun
```

Puis ouvrir https://localhost:8443

Variables d'environnement reconnues : `CARD_ENCRYPTION_KEY`, `DB_USERNAME`, `DB_PASSWORD`, `TLS_PRIVATE_KEY`, `TLS_CERTIFICATE`, `TLS_CA_CERTIFICATE`. Sans `CARD_ENCRYPTION_KEY`, une clé d'exemple est utilisée : à ne pas garder hors d'un environnement de test.

## Structure

```
src/main/java/.../domain/            entités et port du dépôt
src/main/java/.../usecase/           cas d'usage (créer, lister les réservations)
src/main/java/.../infrastructure/    sécurité, persistance, contrôleurs web
src/main/resources/                  configuration et templates Thymeleaf
.github/workflows/                   pipelines de sécurité
.semgrep/                            règles Semgrep
```

## Limites connues

- La console H2 reste activée et exclue de la protection CSRF : à couper hors développement.
- Les comptes sont en mémoire, pas en base.
- La route `/xss` est vulnérable par choix : ne pas déployer l'application telle quelle.
