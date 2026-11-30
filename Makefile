MAIN_SOURCES := $(shell find src/main/java -name '*.java')
TEST_SOURCES := $(shell find src/test/java -name '*.java')

.PHONY: build run test screenshots clean

build:
	mkdir -p out/main
	javac -d out/main $(MAIN_SOURCES)

run: build
	java -cp out/main tictactoe.Main

test: build
	mkdir -p out/test
	javac -d out/test -cp out/main $(TEST_SOURCES)
	java -cp out/main:out/test tictactoe.AllTests

# Needs a display. On a headless machine: xvfb-run -a make screenshots
screenshots: build
	mkdir -p out/test
	javac -d out/test -cp out/main $(TEST_SOURCES)
	java -cp out/main:out/test tictactoe.ScreenshotTool docs/screenshots

clean:
	rm -rf out
