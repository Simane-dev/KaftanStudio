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

Les photos choisies sont copiées dans le dossier `images/`.
Les fichiers .fxml s'ouvrent avec Scene Builder (clic droit > Open with SceneBuilder).
