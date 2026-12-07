STUDENT_ID ?= 23010359

JAVAC := javac
JAR := jar

BUILD_DIR := build
DIST_DIR := dist

PART1_SRC := part1-activity/src
PART2_SRC := part2-huffman/src

PART1_JAR := $(DIST_DIR)/activity_$(STUDENT_ID).jar
PART2_JAR := $(DIST_DIR)/huffman_$(STUDENT_ID).jar

.PHONY: all part1 part2 clean

all: part1 part2

part1:
	@mkdir -p $(BUILD_DIR)/part1 $(DIST_DIR)
	$(JAVAC) -d $(BUILD_DIR)/part1 $$(find $(PART1_SRC) -name '*.java')
	cp -r $(PART1_SRC)/* $(BUILD_DIR)/part1/
	$(JAR) cfe $(PART1_JAR) activity.Main -C $(BUILD_DIR)/part1 .
	@echo "Built $(PART1_JAR)"

part2:
	@mkdir -p $(BUILD_DIR)/part2 $(DIST_DIR)
	$(JAVAC) -d $(BUILD_DIR)/part2 $$(find $(PART2_SRC) -name '*.java')
	cp -r $(PART2_SRC)/* $(BUILD_DIR)/part2/
	$(JAR) cfe $(PART2_JAR) huffman.Main -C $(BUILD_DIR)/part2 .
	@echo "Built $(PART2_JAR)"

clean:
	rm -rf $(BUILD_DIR) $(DIST_DIR)
