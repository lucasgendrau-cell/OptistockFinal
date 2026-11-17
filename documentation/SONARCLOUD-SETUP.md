# Activer l'analyse SonarCloud

Le job `sonar-analysis` du pipeline (`.github/workflows/ci.yml`) est prêt
mais **ignoré** tant que la variable `SONAR_ORGANIZATION` n'existe pas. Le
plugin `sonar-maven-plugin` 5.6.0.6792 est déjà déclaré dans les 9 `pom.xml`.

1. Se connecter sur https://sonarcloud.io avec le compte GitHub et importer
   l'organisation (gratuit pour un dépôt public).
2. Créer un jeton : *My Account > Security > Generate Token*.
3. Dans GitHub, dépôt `OptistockFinal` > *Settings > Secrets and variables >
   Actions* :
   - **Secret** `SONAR_TOKEN` = le jeton ;
   - **Variable** `SONAR_ORGANIZATION` = la clé de l'organisation SonarCloud.
4. Dans SonarCloud, désactiver l'« Automatic Analysis » (l'analyse est faite
   par la CI).
5. Pousser un commit : 9 projets `optistock-<service>` apparaissent avec la
   qualité, la sécurité, la dette technique et les duplications.

Pour la couverture de code, ajouter le plugin JaCoCo (`prepare-agent` +
`report`) aux `pom.xml` : SonarCloud lit `target/site/jacoco/jacoco.xml`.
