# CAR-HMS - Club Cairn

Application de gestion des randonnées du Club Cairn (SEG 3502, équipe uOCode-10).

## Lancer/Compiler l’application

Depuis le dossier `projet/`, avec Docker et Docker Compose:

```sh
docker compose up -d
```

Ouvrir **http://localhost:8080** une fois le démarrage de Spring et les migrations terminé. Les courriels de démonstration sont capturés dans **http://localhost:8025** (Mailpit). L’application et Mailpit ne sont publiés que sur l’interface locale. Les données SQL persistent dans le volume `db-data`. Les comptes et invitations sont créés à la première initialisation du volume. Un restart ne remet pas les données à zéro.

## Utilisateurs par défaut (Rôle - Courriel - MDP)
- Administrateur - admin@cairn.example - Cairn-Demo-2026!
- Organisatrice certifiée - organisateur@cairn.example - Cairn-Demo-2026!
- Randonneur - randonneur@cairn.example - Cairn-Demo-2026!
- 2ème randonneur - randonneur2@cairn.example - Cairn-Demo-2026!

Codes d’invitation à usage unique: `CAIRN-INVITE-01`, `CAIRN-INVITE-02`, `CAIRN-INVITE-03`, `CAIRN-INVITE-04`. Utiliser une adresse fictive différente de celles du tableau. La randonnée "Démo - Une place disponible" permet de vérifier la confirmation puis la liste d’attente avec les deux randonneurs. Pour une autre instance sans effacer vos données, arrêter la première instance et démarrer avec `docker compose -p cairn-reprise up`. Vous pouvez aussi supprimer le volume après avoir arrêté le Compose.

## Compiler et vérifier localement

Prérequis: Java 21, Node.js 22.12+ (ou 24) et npm.

```sh
cd projet
./gradlew test
./gradlew bootJar
cd frontend
npm ci
npm run build
```

Pour développer l’interface avec rechargement, faire tourner Compose à `localhost:8080`, puis lancer `npm start` depuis `projet/frontend` et ouvrir http://localhost:4200. Le serveur Angular redirige `/api` vers le backend via le proxy Compose.

*Il ne faut pas oublier de changer les hostnames du `application.properties` menant à la DB ou Mailpit.