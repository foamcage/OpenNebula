package zip.nebula.loader;

import java.awt.GraphicsEnvironment;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class ModInstallerNotice {
   public static boolean a;

   public static void main(String[] strs) {
      int a2 = Loader.a;
      if (a2 == 0) {
         if (GraphicsEnvironment.isHeadless()) {
            System.out.println("This is a Minecraft Mod. Place this file in your 'mods' folder.");
            return;
         }

         try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
         } catch (Exception ex) {
         }
      }

      String str = "Nebula Mod Information";
      String str2 = "This file is a Minecraft Mod.\nYou are currently running it as an executable, but it is meant\nto be loaded by the game.\nPlease move this file into your Minecraft 'mods' folder.\nThe mod loader you have to use is fabric.";
      JOptionPane.showMessageDialog(null, str2, str, 1);
      if (a2 != 0) {
         a = !a;
      }
   }
}
