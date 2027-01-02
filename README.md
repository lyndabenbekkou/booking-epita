# booking-epita

Projet de cours à l'EPITA : on part d'une appli de réservation Spring Boot pleine de failles, et il faut la sécuriser.

Ce qui a été corrigé :

- HTTPS sur le port 8443
- jeton CSRF sur le formulaire de réservation
- mots de passe en bcrypt, `/dashboard` réservé aux admins
- cookie de session en `SameSite=Strict`
- numéros de carte chiffrés en base (AES-GCM) et masqués à l'affichage

Côté CI, Semgrep et OSV-Scanner analysent chaque pull request et ne remontent que les nouvelles failles. Il y a aussi une règle Semgrep maison pour les XSS dans `.semgrep/`. La [PR 1](https://github.com/lyndabenbekkou/booking-epita/pull/1) a servi à tester tout ça avec une dépendance vulnérable.

## Lancer

Il faut un JDK 25 et [mkcert](https://github.com/FiloSottile/mkcert).

```bash
git clone https://github.com/lyndabenbekkou/booking-epita.git
cd booking-epita

mkdir -p tls
mkcert -install
mkcert -cert-file tls/localhost-cert.pem -key-file tls/localhost-key.pem localhost
cp "$(mkcert -CAROOT)/rootCA.pem" tls/rootCA.pem

export CARD_ENCRYPTION_KEY="une-cle-de-32-caracteres-exactem"
./gradlew bootRun
```

Puis https://localhost:8443

**À ne pas déployer :** la route `/xss` est vulnérable exprès pour tester Semgrep, la console H2 est ouverte et les comptes sont en mémoire.
