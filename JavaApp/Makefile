# Portal Launcher - Java Build System
# Prerequisite variables
SOURCEDIR := src
OUTPUTDIR := build
# MobTimise: Custom directory for your optimization source
MOBTIMISE_DIR := src/mobtimise 

SOURCES := $(shell find $(SOURCEDIR) -type f -name '*.java')
CLASSES := $(SOURCES:$(SOURCEDIR)/%.java=$(OUTPUTDIR)/%.class)

TARGETS := $(shell find $(SOURCEDIR) -mindepth 1 -maxdepth 1 -type d)
TARGETS := $(TARGETS:$(SOURCEDIR)/%=$(OUTPUTDIR)/%.jar)

# Portal Specific: Add MobTimise to the target list
TARGETS += $(OUTPUTDIR)/mobtimise.jar

# Add all jars to classpath and allow compiling with private API
# Added portal-specific library paths
JCFLAGS := -cp "$(subst $() $(),:,$(wildcard $(SOURCEDIR)/*/):$(wildcard libs/*/*.jar))" -XDignore.symbol.file

all: $(TARGETS)
	@echo "Portal Launcher Java Components Built Successfully."

# PadLimits/MobTimise: Safety check for empty classes
check_empty_classes:
	@set -e
	@echo "Portal Build: Checking for integrity..."
	$(eval EMPTY_CLASSES := $(shell find $(OUTPUTDIR) -name '*.class' -size 0))
	@if [ -n "$(EMPTY_CLASSES)" ]; then \
		echo "Error: found empty class files in $@: $(EMPTY_CLASSES)"; \
		exit 1; \
	fi

# Rules for building java class
$(CLASSES): $(OUTPUTDIR)/%.class: $(SOURCEDIR)/%.java
	@set -e
	$(eval TARGET=$(word 2, $(subst /, ,$@)))
	@mkdir -p $(OUTPUTDIR)/classes
	@mkdir -p $(dir $@)
	@echo "Compiling Portal Source: $<"
	@$(BOOTJDK)/javac $(JCFLAGS) -d $(OUTPUTDIR)/classes $<
	@cp $(@:$(OUTPUTDIR)/$(TARGET)/%.class=$(OUTPUTDIR)/classes/%*.class) $(dir $@)/

# Portal Launcher Core Jar
$(OUTPUTDIR)/launcher.jar: $(CLASSES) check_empty_classes
	@set -e
	@echo "Packaging Portal Core: $@"
	@$(BOOTJDK)/jar -cf $@ -C $(basename $@) .

# MobTimise Jar: Your custom optimization mod
$(OUTPUTDIR)/mobtimise.jar: $(CLASSES)
	@set -e
	@echo "Packaging MobTimise Engine: $@"
	@mkdir -p $(OUTPUTDIR)/mobtimise_temp
	@cp -R $(OUTPUTDIR)/mobtimise/* $(OUTPUTDIR)/mobtimise_temp/
	@$(BOOTJDK)/jar -cf $@ -C $(OUTPUTDIR)/mobtimise_temp .

$(OUTPUTDIR)/lwjgl.jar: $(CLASSES) check_empty_classes
	@set -e
	@echo "Creating LWJGL Bridge for Portal: $@"
	@mkdir -p $(OUTPUTDIR)/lwjgl_lib
	@cd $(OUTPUTDIR)/lwjgl_lib && find ../../libs/lwjgl -name 'lwjgl*.jar' -exec $(BOOTJDK)/jar -xf {} \; && rm -rf META-INF
	@cp -R $(OUTPUTDIR)/lwjgl/* $(OUTPUTDIR)/lwjgl_lib/
	@$(BOOTJDK)/jar -cf $@ -C $(OUTPUTDIR)/lwjgl_lib .

clean:
	@echo "Cleaning Portal Build Workspace..."
	rm -rf $(OUTPUTDIR)

.SUFFIXES: .java
.PHONY: all clean check_empty_classes
