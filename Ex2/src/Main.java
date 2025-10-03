public class Main {
    public static void main(String[] args) {
        ConfigurationManager mgr = new ConfigurationManager();
        mgr.addSource(new FileConfigSource("D:/Java-Day-5/Ex2/src/config.properties"));

        try {
            mgr.start();

            Configuration cfg = mgr.getConfiguration();
            cfg.addValidator("port", v -> {
                try {
                    int x = Integer.parseInt(String.valueOf(v));
                    return x >= 1 && x <= 65535;
                } catch (Exception ex) {
                    return false;
                }
            });

            Integer port = cfg.get("port", Integer.class, 8080);
            String user = cfg.get("db.user", String.class, "root");

            String encPwd = cfg.get("db.pwd", String.class, "");
            String pwd = EncryptionUtil.decrypt(encPwd);

            System.out.println("Port: " + port);
            System.out.println("DB User: " + user);
            System.out.println("DB Pwd (decrypted): " + pwd);

            cfg.addChangeListener(newCfg -> {
                System.out.println("Config changed: " + newCfg);
            });

            Thread.sleep(60_000);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
