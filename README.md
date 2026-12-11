# Legacy Finance - demo de refactoring en 10 minutes

Support volontairement legacy, limite a trois classes metier : `Customer`,
`Portfolio` et `TradeProcessor`, plus `Main`. Java 8, sans dependance applicative,
Stream API, Optional, record ni design pattern. Les donnees et baremes sont
fictifs ; ce code n'est pas destine a la production.

## Execution

Avec un JDK 8 et Maven :

```text
mvn clean package
java -jar target/legacy-finance-1.0-SNAPSHOT.jar
```

Sans Maven (creer `target/classes` au prealable) :

```text
javac -source 1.8 -target 1.8 -d target/classes src/main/java/demo/inetum/*.java
java -cp target/classes demo.inetum.Main
```

## Scenario court

Trois achats (action, obligation, fonds), puis un achat refuse faute de
tresorerie. Le traitement calcule le score client, les frais selon le produit,
le pays (FR/BE), le canal et le statut, les taxes, la commission du conseiller
et le risque du portefeuille. Tous les montants sont en EUR ; les positions
sont conservees a leur valeur d'achat, sans cours de marche ni ventes.
Le releve mensuel est un instantane cumulatif de la session : la periode
est un titre, pas un filtre. Les frais de garde sont indicatifs, non debites.

## Fil conducteur de la demonstration

| Temps | Sujet |
| --- | --- |
| 0-2 min | Executer Main et reperer la longue methode processTrade |
| 2-5 min | Extract Method sur les frais, puis isoler calcul et effets de bord |
| 5-7 min | Reperer les copies du risque et des reductions, envisager Extract Class |
| 7-9 min | Introduce Parameter Object sur l'adresse et Value Object sur les montants |
| 9-10 min | Evoquer enum produit et remplacement du switch par une Strategy |

Le code initial reste sans refactoring : champs publics, listes paralleles
type/montant, double financiers, strings/nombres magiques, if/else imbriques,
longue liste de parametres, Feature Envy, logs System.out.println et rapports
par concatenation. TradeProcessor melange validation, scoring, calculs,
mise a jour du portefeuille, journal et rapport, violant SRP et Open Closed.
Le calcul et la classification du risque sont volontairement dupliques
entre le traitement et le rapport, ainsi que la reduction VIP/PREMIUM.
