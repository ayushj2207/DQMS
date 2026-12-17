# DQMS Web - Stage 1

## Setup (once)
    brew install openjdk@21 maven tomcat@10 mysql
    brew services start mysql
In Terminal, type `cd `, drag the DQMS-Web folder in, press Enter. Then:

    mysql -u root < sql/database.sql
    cp src/main/resources/db.properties.example src/main/resources/db.properties

Add `-p` to the mysql command and edit db.properties if root has a password.
VS Code extensions: "Extension Pack for Java".

## Run
    sh run.sh
Open http://localhost:8080/dqms/login.html (public board: /dqms/display.html).

## Demo logins
admin/admin123, reception1/rec123, doctor1, doctor2, doctor3 (doc123)

## Progress
Stage 1 done. Next: 2 dashboard and registration, 3 queue and doctor, 4 live display, 5 reports and testing.
