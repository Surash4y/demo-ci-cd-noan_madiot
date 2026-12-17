## TP 07
| Run     | Heure | Durée | Lien du run                                                                            |
| ------- |-------|-------|----------------------------------------------------------------------------------------|
| prévu   | 11:30 | 5min  |                                                                                        |
| 1er run | 11:30 | 25sec | https://github.com/Surash4y/demo-ci-cd-noan_madiot/actions/runs/49520212788/attempts/1 |
| 2e run  | 11:40 | 22sec | https://github.com/Surash4y/demo-ci-cd-noan_madiot/actions/runs/49520212788            |
Sur le premier run maven n'est pas trouvé
sur le second run maven est trouvée dans le cache car j'imagine auto installée depuis la premeire run
1er run : maven cache is not found

2e run  : Cache restored from key: setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f
Cause : au 1er run, aucun cache n'existait, donc Maven a téléchargé toutes les dépendances du projet depuis Maven Central, puis l'étape « Post setup-java » a sauvegardé ~/.m2/repository dans le cache ; au 2e run, ce cache (~23 MB) est restauré, donc les dépendances ne sont plus téléchargées, d'où le run plus court.
Je pense que c'est la branche 25 car c'est la version la plus récente
run mvn -verify a pas fonctionné sur la branche 21 car elle est pas dans la bonne version (25)

le job sera vert mais sans artifact, car par défaut l'upload ne fait qu'un avertissement s'il ne trouve rien
Ligne de l'upload : `Warning: No files were found with the provided path: dossier-inexistant/. No artifacts will be uploaded.`

TP 08 -
5- refactor, on voit que c'est la meme structure de code qui s'execute on peut donc faire en sorte d'avoir une seule structure et qui change en fonction de minor, patchv, major.
et les test sont encore verts

7-hypothese : le build ne passera pas car la methode nextPatch n'est pas appelée.
reel : le build passe meme si nextpatch nest pas appelée
Rule violated for class org.sebsy.cicd.Version: instructions covered ratio is 0.83, but expected minimum is 0.99
c'est ce qu'on a si le score minimum n'ets pas respecté

le pari annonçait nextPatch non appelée, c'est confirmé (en rouge). Mais le rapport 
montre aussi deux throw jamais exécutés (nombres négatifs et lettres dans parse). 
Le tout fait 83 % > 80 %, donc le build passe


8- tests ajoutes : nextPatch (1.4.2 -> 1.4.3), parse("a.b.c") rejete, new Version(-1,0,0) rejete, 1.4.3 > 1.4.2.
Resultat : 11 tests verts, Version a 100 % des instructions couvertes (150/150), seuil remis a 0.80 : All coverage checks have been met.

12-
[ERROR] Low: Comparison of String objects using == or != in org.sebsy.cicd.App.health(HttpExchange) [org.sebsy.cicd.App] At App.java:[line 38] ES_COMPARING_STRINGS_WITH_EQ
erreur renvoyé par les jobs
Ce que la règle reproche : == compare l'adresse des deux String et non leur contenu, donc HEALTH=d
own ne serait jamais reconnu.
https://github.com/Surash4y/demo-ci-cd-noan_madiot/actions/runs/50091101141/job/154437203356?pr=2

Local vs CI : même verdict (rouge avec le défaut, vert après correction), même règle ES_COMPARING_
STRINGS_WITH_EQ.
Différences d'environnement : langue des messages (FR en local, EN en CI) et JDK (25 en local, 21
+ 25 en CI) ; elles ne changent pas le verdict.
