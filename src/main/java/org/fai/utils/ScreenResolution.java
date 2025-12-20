package org.fai.utils;
import java.awt.DisplayMode;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;

import javax.swing.JFrame;

public class ScreenResolution {

	
	 
	  public static  void buildGUI()
	  {
		 final JFrame f = new JFrame();
		 f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
	      GraphicsDevice graphics = GraphicsEnvironment.getLocalGraphicsEnvironment()
	         .getDefaultScreenDevice();
	      graphics.setFullScreenWindow(f);
	      graphics.setDisplayMode(new DisplayMode(1440, 900, 32, 60));
	      f.setVisible(true);
	   
	  }
	  public static void main(String args[]) {
		  ScreenResolution.buildGUI();
	  }
	}
