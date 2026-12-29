package com.medicore;

import com.medicore.core.Accounts;
import com.medicore.core.Hospital;
import com.medicore.core.Portal;
import com.medicore.core.Users;
import com.medicore.modules.Registry;
import com.medicore.web.Router;
import com.medicore.web.Server;

import java.io.IOException;
import java.nio.file.Path;

public final class App {
    private App() { }

    public static Server create(Path dataDir, Path staticDir) {
        Router router = new Router();
        Hospital hospital = new Hospital(dataDir);
        hospital.register(router);
        Registry.register(router, dataDir);
        Users users = new Users(dataDir);
        new Accounts(users, hospital.doctors(), Registry.DEPARTMENTS).register(router);
        Portal portal = new Portal(dataDir, hospital, users);
        portal.register(router);
        return new Server(router, users, staticDir, portal::decorate);
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getProperty("port", "8080"));
        String host = System.getProperty("host", "127.0.0.1");
        create(Path.of("data"), Path.of("static")).start(host, port);
        System.out.println("MediCore is running at http://localhost:" + port);
    }
}
