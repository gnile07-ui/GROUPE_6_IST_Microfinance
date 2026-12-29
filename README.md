# Nous avons nommé la microfinance "Faso Finance" - Groupe 6

## Prérequis
JDK 11 ou plus, MySQL.

## Installation
1. Exécuter `database.sql` dans MySQL.
2. Copier `config.example.properties` en `config.properties` et saisir son mot de passe.

## Lancement
javac -encoding UTF-8 --release 11 -cp src -d bin src/App.java
java -cp "bin;lib/*" App


## Comptes de test
- Agent : agent / agent123
- Responsable : chef / chef123