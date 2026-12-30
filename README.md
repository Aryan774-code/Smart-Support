# Smart Support

A Claude chatbot that runs as a desktop app on your own computer: an Angular web app served by a Spring Boot backend.

## Install (Linux)

Needs Java 17, Node.js, Python 3 with GTK 3, and a Chromium-based browser such as Brave.

```bash
./install.sh
```

Then open **Smart Support** from your app menu. The first time, it asks for your Claude API key.
Closing the window also stops the backend.

The key is stored in `~/.config/smart-support/api-key`, outside this repository and readable only by your user.
To change it, close the app and open **Smart Support: change API key**.

The model is set by `claude.model` in `backend/src/main/resources/application.properties`.
Run `./install.sh` again after changing it.

To uninstall, delete `~/.local/share/smart-support`, `~/.config/smart-support`
and `~/.local/share/applications/smart-support*.desktop`.
