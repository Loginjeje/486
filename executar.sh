javac -d out $(find src -name "*.java")
java -cp "out:lib/sqlite-jdbc.jar" Main