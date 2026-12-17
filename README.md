# Kaftan Studio

Application JavaFX de gestion de location de caftans (MVC + DAO + JDBC + MySQL).

## Installation (Eclipse)
1. Lancer MySQL (XAMPP/WAMP) puis exécuter `sql/kaftan_studio.sql` dans phpMyAdmin.
2. Eclipse : File > Import > General > Existing Projects into Workspace > choisir le dossier KaftanStudio.
3. Build Path > Add External JARs : `mysql-connector-j-x.x.x.jar` et les jars de JavaFX (`javafx-sdk/lib/*.jar`).
4. Run Configurations > Arguments > VM arguments :
   `--module-path "C:\chemin\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml`
5. Adapter USER / PASSWORD dans `util/DBConnection.java`.
6. Lancer `com.kaftanstudio.Main`.

## Authentification administrateur
- Si la base `kaftan_studio` existe déjà, exécuter uniquement `sql/authentification.sql` dans phpMyAdmin. Pour une nouvelle installation, `sql/kaftan_studio.sql` crée aussi cette table.
- Au premier lancement, l'écran demande de créer le premier compte administrateur.
- Les mots de passe sont stockés sous forme de hash PBKDF2, jamais en clair.
- La récupération utilise un code à 6 chiffres envoyé par SMTP, valable 10 minutes et limité à 5 tentatives.
- Pour l'envoi Gmail, activer la validation en deux étapes du compte expéditeur et créer un mot de passe d'application. Ne pas utiliser le mot de passe Gmail normal.
- Définir les variables d'environnement Windows `KAFTAN_MAIL_USER` (adresse Gmail expéditrice) et `KAFTAN_MAIL_PASSWORD` (mot de passe d'application Gmail), puis redémarrer Eclipse.
- Exemple dans l'invite de commandes avant de lancer Eclipse :
  `set KAFTAN_MAIL_USER=adresse@gmail.com`
  `set KAFTAN_MAIL_PASSWORD=mot_de_passe_application`
- Ne jamais publier ces valeurs sur GitHub. Pour un autre fournisseur, adapter l'hôte et le port dans `util/EmailService.java`.

Les photos choisies sont copiées dans le dossier `images/`.
Les fichiers `.fxml` s'ouvrent avec Scene Builder.
