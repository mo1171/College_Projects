build: run
# Define the directories
SRC_DIR := gui
CLASS_DIR := classes

# Use find to locate all Java files in subdirectories
JAVA_FILES := $(shell find $(SRC_DIR) -name "*.java")

# Define the target for compilation
compile: $(JAVA_FILES)
	javac -d $(CLASS_DIR) $(JAVA_FILES)

run:
	java -cp $(CLASS_DIR) gui.AutomataEditor
	
