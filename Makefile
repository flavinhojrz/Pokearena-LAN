JAVAC = javac
JAVA = java
ZIP = zip

SERVER_SRC = BattleServer
CLIENT_SRC = BattleClient

BUILD_DIR = build
SERVER_BUILD = $(BUILD_DIR)/server
CLIENT_BUILD = $(BUILD_DIR)/client

PORT ?= 5000
HOST ?= localhost

PDF ?= Especificacao_Tecnica_PokeArena_Flavio_Oliveira.pdf
ZIP_NAME ?= flavio-oliveira-silva-junior.zip

.PHONY: all server client run-server run-client clean zip check-pdf

all: server client

server:
	mkdir -p $(SERVER_BUILD)
	$(JAVAC) -d $(SERVER_BUILD) $(SERVER_SRC)/*.java

client:
	mkdir -p $(CLIENT_BUILD)
	$(JAVAC) -d $(CLIENT_BUILD) $(CLIENT_SRC)/*.java

run-server: server
	$(JAVA) -cp $(SERVER_BUILD) Server $(PORT)

run-client: client
	$(JAVA) -cp $(CLIENT_BUILD) Client $(HOST) $(PORT)

clean:
	rm -rf $(BUILD_DIR)
	rm -f $(SERVER_SRC)/*.class
	rm -f $(CLIENT_SRC)/*.class
	rm -f $(ZIP_NAME)

check-pdf:
	@test -f "$(PDF)" || (echo "ERRO: PDF não encontrado: $(PDF)" && exit 1)

zip: clean check-pdf
	$(ZIP) -r $(ZIP_NAME) BattleServer BattleClient README.md Makefile $(PDF)
	@echo "Arquivo gerado: $(ZIP_NAME)"