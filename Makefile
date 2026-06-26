.PHONY: compile jar run-toy clean

JAVA_SOURCES := $(shell find src/main/java -name "*.java")

compile:
	mkdir -p target/classes
	javac --release 21 -d target/classes $(JAVA_SOURCES)

jar: compile
	printf "Manifest-Version: 1.0\nMain-Class: org.uscope.Main\n\n" > target/MANIFEST.MF
	jar cfm target/uscope.jar target/MANIFEST.MF -C target/classes .

run-toy: jar
	java -jar target/uscope.jar --graph configs/toy_graph.json --query configs/point_td_query.json --out -

clean:
	rm -rf target out
