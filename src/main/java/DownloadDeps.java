import java.net.URL;
import java.io.*;

public class DownloadDeps {
    public static void main(String[] args) throws Exception {
        String m2 = System.getProperty("user.home") + "/.m2/repository";
        String[][] deps = {
            {"org/slf4j", "slf4j-api", "2.0.9"},
            {"org/slf4j", "slf4j-simple", "2.0.9"}
        };
        
        for (String[] dep : deps) {
            String url = String.format("https://repo1.maven.org/maven2/%s/%s/%s/%s-%s.jar",
                dep[0], dep[1], dep[2], dep[1], dep[2]);
            String path = String.format("%s/%s/%s/%s/%s-%s.jar",
                m2, dep[0], dep[1], dep[2], dep[1], dep[2]);
            
            File f = new File(path);
            if (!f.exists()) {
                f.getParentFile().mkdirs();
                System.out.println("Downloading " + url);
                try (InputStream in = new URL(url).openStream();
                     OutputStream out = new FileOutputStream(f)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                    }
                    System.out.println("Downloaded to " + path);
                }
            } else {
                System.out.println("Already exists: " + path);
            }
        }
    }
}
