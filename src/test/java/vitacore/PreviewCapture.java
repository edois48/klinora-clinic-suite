package vitacore;

import vitacore.db.DbConfig;
import vitacore.db.DatabaseService;
import vitacore.model.Oturum;
import vitacore.ui.LoginDialog;
import vitacore.ui.MainFrame;
import vitacore.ui.components.Tema;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/** Gercek Swing pencerelerinden farkli ekran boyutlari ve moduller icin onizleme goruntuleri uretir. */
public final class PreviewCapture {
    private static final File OUT = new File("onizlemeler");
    private record Shot(String page,String file,int width,int height,boolean dark) {}
    private static final Shot[] SHOTS={
        new Shot("dashboard","Klinora-Swing-Ana-Panel.png",1440,900,false),
        new Shot("departments","Klinora-Swing-Poliklinikler.png",1440,900,false),
        new Shot("doctors","Klinora-Swing-Doktorlar.png",1440,900,false),
        new Shot("appointments","Klinora-Swing-Randevular.png",1440,900,false),
        new Shot("dashboard","Klinora-Swing-Karanlik-Tema.png",1440,900,true),
        new Shot("dashboard","Klinora-Swing-Kucuk-Ekran.png",1000,760,false),
        new Shot("assistant","Klinora-Swing-Akilli-Asistan.png",1440,900,false),
        new Shot("wellness","Klinora-Swing-Saglikli-Yasam.png",1440,900,false),
        new Shot("news","Klinora-Swing-WHO-Saglik-Gundemi.png",1440,900,false),
        new Shot("dermo","Klinora-Swing-Dermokozmetik.png",1440,900,false)
    };
    private PreviewCapture() {}
    public static void main(String[] args) {
        OUT.mkdirs();
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception ignored) {}
        SwingUtilities.invokeLater(() -> capture(0));
    }
    private static void capture(int index) {
        if (index >= SHOTS.length) {
            Tema.koyuTema(false);
            LoginDialog login = new LoginDialog(null,new DatabaseService(DbConfig.load()),session->{},"Randevu oluşturmak ve kişisel işlemlere erişmek için giriş yapın.",false);
            new Timer(1800, e -> { save(login,"Klinora-Swing-Giris.png"); ((Timer)e.getSource()).stop(); login.dispose(); captureRegister(); }).start();
            login.setVisible(true);
            return;
        }
        Shot shot=SHOTS[index];Tema.koyuTema(shot.dark());
        Oturum demo = new Oturum(1,"preview","Klinik Yöneticisi","admin",null,null);
        MainFrame frame = new MainFrame(new DatabaseService(DbConfig.load()), demo, true);
        frame.setVisible(true);
        frame.setSize(shot.width(),shot.height());
        frame.setLocationRelativeTo(null);
        frame.dispatchEvent(new java.awt.event.ComponentEvent(frame, java.awt.event.ComponentEvent.COMPONENT_RESIZED));
        frame.showPreviewPage(shot.page());
        new Timer(1800, e -> { save(frame,shot.file()); ((Timer)e.getSource()).stop(); frame.dispose(); capture(index+1); }).start();
    }
    private static void captureRegister(){
        LoginDialog register=new LoginDialog(null,new DatabaseService(DbConfig.load()),session->{},"Yeni hasta hesabınızı oluşturun.",true);
        new Timer(1800,e->{save(register,"Klinora-Swing-Kayit.png");((Timer)e.getSource()).stop();register.dispose();System.exit(0);}).start();
        register.setVisible(true);
    }
    private static void save(Window window, String file) {
        try {
            BufferedImage image;
            if(window instanceof Dialog) {
                image=new Robot().createScreenCapture(window.getBounds());
            } else {
                JRootPane root=((RootPaneContainer)window).getRootPane();
                image=new BufferedImage(root.getWidth(),root.getHeight(),BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics=image.createGraphics();root.printAll(graphics);graphics.dispose();
            }
            ImageIO.write(image,"png",new File(OUT,file));
        }
        catch(Exception ex) { ex.printStackTrace(); }
    }
}
