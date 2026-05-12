JAVAC = javac
JAVA = java

SERVER_SRC = BattleServer
CLIENT_SRC = BattleClient

BUILD_DIR = build
SERVER_BUILD = $(BUILD_DIR)/server
CLIENT_BUILD = $(BUILD_DIR)/client

PORT ?= 5000
HOST ?= localhost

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
