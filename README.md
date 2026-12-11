# Legacy Finance - demo de refactoring en 10 minutes

Support de demonstration en Java 21, sans dependance applicative. Les donnees et
baremes sont fictifs ; ce code n'est pas destine a la production.

## Execution

Avec un JDK 21 et Maven :

```text
mvn clean package
java -jar target/legacy-finance-1.0-SNAPSHOT.jar
```

Sans Maven (creer `target/classes` au prealable) :

```text
javac --release 21 -d target/classes src/main/java/demo/inetum/*.java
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

## Organisation

`TradeProcessor` conserve les points d'entree publics pour les ordres et les
releves. Le score client et les frais d'ordre sont calcules respectivement par
`CustomerScoreCalculator` et `TradeChargeCalculator`. `MonthlyReportGenerator`
produit le releve ; `ProductType`, `RiskCalculator` et `DiscountCalculator`
regroupent les baremes et calculs partages.

Les contrats existants restent en place, notamment les champs publics et les
listes paralleles de types et montants dans `Portfolio`. Les montants utilisent
encore des `double` et le rapport est construit par concatenation.

Les tests de caracterisation utilisent JUnit 4 et s'executent avec `mvn test`.
