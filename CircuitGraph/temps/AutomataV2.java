package gui;



import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Label;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
class Node2 implements Serializable  {
    private static final long serialVersionUID = 1L;

	@Override
	public String toString() {
		return label +"";
	}

	private int x, y;
    private  int label ;
    private static int cnt = 0 ;
    private final int diameter = 16;

    public Node2(int x, int y ) {
        this.x = x;
        this.y = y;
        cnt++ ;
        this.label = cnt ;
    }

    public void draw(Graphics g) {
        g.setColor(Color.RED);
        g.fillOval(x, y, diameter, diameter);
        g.setColor(Color.BLACK);
        g.drawOval(x, y, diameter, diameter);

        int X = this.getCenterX();
        int Y = this.getCenterY();
        Font labelFont = new Font("Arial", Font.BOLD, 20);  // Set your desired font and size
        g.setFont(labelFont);
        g.drawString(String.valueOf(label), X+20 , Y +20);
    }

    public boolean isInside(int pointX, int pointY) {
        return (pointX >= x && pointX <= x + diameter && pointY >= y && pointY <= y + diameter);
    }

    public int getCenterX() {
        return x + diameter / 2;
    }

    public int getCenterY() {
        return y + diameter / 2;
    }

	
}

class Branch2 implements Serializable ,Comparable<Branch2> {
    static long getSerialversionuid() {
		return serialVersionUID;
	}
	Integer getComponetValue() {
		return componetValue;
	}
	Integer getVSvalue() {
		return VSvalue;
	}
	Integer getCSvalue() {
		return CSvalue;
	}
	Color getColor() {
		return color;
	}
	boolean isUp() {
		return up;
	}

	private static final long serialVersionUID = 1L;
	@Override
	public String toString() {
		return label + " " + fromNode2 + " " + toNode2 + " " + componetValue + " " + VSvalue + " " + CSvalue  ; 
	}

	private Node2 fromNode2;
    Node2 getFromNode2() {
		return fromNode2;
	}
	Node2 getToNode2() {
		return toNode2;
	}

	private Node2 toNode2;
    private String label;
    String getLabel() {
		return label;
	}
	void setLabel(String label) {
		this.label = label;
	}

	private Integer componetValue;
    private Integer VSvalue ;
    private Integer CSvalue ;
    private boolean isParallel;
    public Double VBranch2 = null ;
    public Double IBranch2 = null ; 
    private Color color = Color.BLACK ;
    void setColor(Color color) {
		this.color = color;
	}
	boolean isParallel() {
		return isParallel;
	}

	private boolean up ;
    private Point arrowCorrPoint ;
    Point getArrowCorrPoint() {
		return arrowCorrPoint;
	}
	public Branch2(Node2 fromNode2, Node2 toNode2, String label,Integer componetValue , Integer VSvalue , Integer CSvalue ) {
        this(fromNode2, toNode2, label, componetValue,VSvalue, CSvalue, false,false) ;
    }
    public Branch2(Node2 fromNode2, Node2 toNode2, String label,Integer componetValue, Integer VSvalue , Integer CSvalue, boolean isParallel,boolean up) {
        this.fromNode2 = fromNode2;
        this.toNode2 = toNode2;
        this.label = label;
        this.componetValue = componetValue ;
        this.VSvalue = VSvalue  ;
        this.CSvalue =  CSvalue ;
        this.isParallel = isParallel;
        this.up = up ;

    }

    private void drawParallelCurve(Graphics2D g2d, int startX, int startY, int endX, int endY, int distance, boolean curveUp) {
        // Calculate the midpoint
        int midX = (startX + endX) / 2;
        int midY = (startY + endY) / 2;

        // Adjust the control points based on the angle
        int controlX1, controlY1, controlX2, controlY2;

        if (Math.abs(endX - startX) > Math.abs(endY - startY)) {
            // Horizontal case
        	// Horizontal case
            controlX1 = startX + distance / 2;
            controlY1 = midY + (curveUp ? -1 : 1) * distance;
            controlX2 = endX - distance / 2;
            controlY2 = midY + (curveUp ? -1 : 1) * distance;
        } else {
            // Vertical case
        	controlY1 = startY + distance / 2;
            controlX1 = midX + (curveUp ? -1 : 1) * distance;
            controlY2 = endY - distance / 2;
            controlX2 = midX + (curveUp ? -1 : 1) * distance;
//            controlX1 = (int) (midX + (curveUp ? -1 : 1) * distance * Math.cos(angle + Math.PI / 2));
//            controlY1 = (int) (midY + (curveUp ? -1 : 1) * distance * Math.sin(angle + Math.PI / 2));
//            controlX2 = (int) (midX + (curveUp ? -1 : 1) * distance * Math.cos(angle + Math.PI / 2));
//            controlY2 = (int) (midY + (curveUp ? -1 : 1) * distance * Math.sin(angle + Math.PI / 2));
        }

        // Draw the curve
        GeneralPath curve = new GeneralPath();
        curve.moveTo(startX, startY);
        curve.curveTo(controlX1, controlY1, controlX2, controlY2, endX, endY);



        g2d.setColor(color);
        g2d.draw(curve);

        // Draw arrow at the end of the curve
        int factor = 75 ;
        if (Math.abs(endX - startX) > Math.abs(endY - startY)) {
        	arrowCorrPoint = drawLabelAndArrowOnCurve(g2d, startX,up ? startY-(distance-factor) :startY+(distance-factor)
        		,endX ,up ?  endY-(distance-factor) :endY+(distance-factor) ,true );
        }
        else {
        	arrowCorrPoint = drawLabelAndArrowOnCurve(g2d, up ? startX-(distance-factor) :startX+(distance-factor),startY
            		,up ?  endX-(distance-factor) :endX+(distance-factor)  ,endY , false);
        }
        // Draw label on the curve

    }



    private Point drawLabelAndArrowOnCurve(Graphics2D g2d, int  startX,int startY, int endX,int endY , boolean horizintal) {
    	// Draw arrow at the middle of the line
        double arrowSize = 20; // Size of the arrowhead
        double arrowAngle = Math.toRadians(20); // Angle of the arrowhead
        // Calculate the midpoint of the line
        int midX = (startX + endX) / 2;
        int midY = (startY + endY) / 2;

        int arrowX1 = (int) (midX - arrowSize * Math.cos(angle(startX, startY, endX, endY) - arrowAngle));
        int arrowY1 = (int) (midY - arrowSize * Math.sin(angle(startX, startY, endX, endY) - arrowAngle));

        int arrowX2 = (int) (midX - arrowSize * Math.cos(angle(startX, startY, endX, endY) + arrowAngle));
        int arrowY2 = (int) (midY - arrowSize * Math.sin(angle(startX, startY, endX, endY) + arrowAngle));

        // Draw arrow line
        g2d.drawLine(midX, midY, arrowX1, arrowY1);
        g2d.drawLine(midX, midY, arrowX2, arrowY2);

        // Draw arrowhead
        GeneralPath arrowHead = new GeneralPath();
        arrowHead.moveTo(midX, midY);
        arrowHead.lineTo(arrowX1, arrowY1);
        arrowHead.lineTo(arrowX2, arrowY2);
        arrowHead.closePath();

        g2d.fill(arrowHead);
        Font labelFont = new Font("Arial", Font.BOLD, 22);  // Set your desired font and size
        g2d.setFont(labelFont);
        if (horizintal)
        g2d.drawString(label, midX, midY-35);
        else 
        	g2d.drawString(label, midX-35, midY);
        return new Point(midX, midY) ;
    }



    public void draw(Graphics2D g2d) {
        if (fromNode2 == null || toNode2 == null) {
            return; // Exit early if either node is null
        }

        int startX = fromNode2.getCenterX();
        int startY = fromNode2.getCenterY();
        int endX = toNode2.getCenterX();
        int endY = toNode2.getCenterY();

        if (isParallel) {
            // Offset for parallel lines
        	drawParallelCurve(g2d, startX, startY, endX, endY, 300, this.up); // Curve goes up

        	g2d.setColor(Color.BLACK);
        	}
        else {
            // Draw regular line
            g2d.setColor(color);
            g2d.drawLine(startX, startY, endX, endY);

            // Draw arrow at the middle of the line
            double arrowSize = 20; // Size of the arrowhead
            double arrowAngle = Math.toRadians(20); // Angle of the arrowhead
            // Calculate the midpoint of the line
            int midX = (startX + endX) / 2;
            int midY = (startY + endY) / 2;

            int arrowX1 = (int) (midX - arrowSize * Math.cos(angle(startX, startY, endX, endY) - arrowAngle));
            int arrowY1 = (int) (midY - arrowSize * Math.sin(angle(startX, startY, endX, endY) - arrowAngle));

            int arrowX2 = (int) (midX - arrowSize * Math.cos(angle(startX, startY, endX, endY) + arrowAngle));
            int arrowY2 = (int) (midY - arrowSize * Math.sin(angle(startX, startY, endX, endY) + arrowAngle));

            // Draw arrow line
            g2d.drawLine(midX, midY, arrowX1, arrowY1);
            g2d.drawLine(midX, midY, arrowX2, arrowY2);
            arrowCorrPoint  = new Point(midX, midY) ; 
            // Draw arrowhead
            GeneralPath arrowHead = new GeneralPath();
            arrowHead.moveTo(midX, midY);
            arrowHead.lineTo(arrowX1, arrowY1);
            arrowHead.lineTo(arrowX2, arrowY2);
            arrowHead.closePath();

            g2d.fill(arrowHead);
            Font labelFont = new Font("Arial", Font.BOLD, 22);  // Set your desired font and size
            g2d.setFont(labelFont);
            if (Math.abs(endX - startX) > Math.abs(endY - startY)) 
            g2d.drawString(label, (startX + endX) / 2, (startY + endY) / 2 -35);
            else 
            	g2d.drawString(label, (startX + endX) / 2 -35, (startY + endY) / 2 );
            g2d.setColor(Color.BLACK);
        }


    }

    private double angle(int x1, int y1, int x2, int y2) {
        return Math.atan2(y2 - y1, x2 - x1);
    }
    @Override
    public int compareTo(Branch2 other) {
        // Compare branches based on their labels
        return this.label.compareTo(other.label);
    }


}

public class AutomataV2 extends JFrame {
	private static int col, row;  
    private static double myMatrix [][];
     private static double tempMatrix [][];
     private static JFrame j;
     static JPanel choosePanel [] = new JPanel[8];
     private static JButton getBandC, drawGraph,
     showMatrix,newMatrix;
     private static int result;
     private static int lastCol , lastRow ;
     private static JTextField inputField [][];
     static DecimalFormat format = new DecimalFormat("0.###############");
    private JPanel canvas;
    private ArrayList<Node2> nodes;
    private ArrayList<Branch2> branches;
    private Node2 firstNode2;
    private Node2 secondNode2;
    private boolean createNode2Mode;
    private boolean createBranch2Mode ;
    private boolean deleteMode  ;
    private JRadioButton tieset ; 
    private JRadioButton cutset ;
    
    public AutomataV2() {
    	
        setTitle("Automata Editor");
        setSize(600, 400);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        nodes = new ArrayList<>();
        branches = new ArrayList<>();
        createNode2Mode = false; // Initially in default mode
        deleteMode =  false;
        createBranch2Mode = false ;
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        canvas = new JPanel() {
        	@Override
        	protected void paintComponent(Graphics g) {
        	    super.paintComponent(g);
        	    drawGrid(g);
        	    Graphics2D g2d = (Graphics2D) g;

        	    // Set a thicker line
        	    g2d.setStroke(new BasicStroke(3));

        	    for (Branch2 branch : branches) {
        	        branch.draw(g2d);
        	    }

        	    // Drawing existing nodes
        	    for (Node2 node : nodes) {
        	        node.draw(g);
        	    }

        	    // Drawing a branch line if the second node is selected
        	    if (firstNode2 != null && secondNode2 != null) {
        	        g.setColor(Color.black);
        	        g.drawLine(firstNode2.getCenterX(), firstNode2.getCenterY(), secondNode2.getCenterX(), secondNode2.getCenterY());
        	    }
        	}

        	private void drawGrid(Graphics g) {
        	    int width = getWidth();
        	    int height = getHeight();
        	    int gridSize = 15;  // Adjust the grid size as needed

        	    g.setColor(Color.lightGray);

        	    // Draw horizontal grid lines
        	    for (int y = 0; y < height; y += gridSize) {
        	        g.drawLine(0, y, width, y);
        	    }

        	    // Draw vertical grid lines
        	    for (int x = 0; x < width; x += gridSize) {
        	        g.drawLine(x, 0, x, height);
        	    }
        	}
        };

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            	if (deleteMode) {
                    // Handle delete mode
                    for (Node2 node : nodes) {
                        if (node.isInside(e.getX(), e.getY())) {
                            // Remove the node and any associated branches
                            nodes.remove(node);
                            branches.removeIf(branch -> branch.getFromNode2() == node || branch.getToNode2() == node);
                            canvas.repaint();
                            return;
                        }
                    }

                    for (Branch2 branch : branches) {
                        // Check if the click is on a branch
                        if (isPointOnBranch2(e.getX(), e.getY(), branch)) {
                            branches.remove(branch);
                            canvas.repaint();
                            return;
                        }
                    }
            	}
                    else if (createNode2Mode) {
                    Node2 newNode2 = new Node2(e.getX(), e.getY());
                    nodes.add(newNode2);
                    canvas.repaint();
                } else if(createBranch2Mode) {
                    for (Node2 node : nodes) {
                        if (node.isInside(e.getX(), e.getY())) {
                            if (firstNode2 == null) {
                                firstNode2 = node;
                            } else {
                                secondNode2 = node;
                                createBranch2WithDialog();
                                canvas.repaint();
                                firstNode2 = null;
                                secondNode2 = null;
                            }
                            break;
                        }
                    }
                }
            }
        });


        canvas.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!createNode2Mode && firstNode2 != null) {
                    secondNode2 = null;
                    canvas.repaint();
                }
            }
        });
        ImageIcon deleteIcon = new ImageIcon("Untitled.png");
        Image cursorImage = deleteIcon.getImage();
       var deleteCursor = Toolkit.getDefaultToolkit().createCustomCursor(cursorImage, new Point(0, 0), "deleteCursor");
       JToolBar fileToolkit = new JToolBar();
       fileToolkit.setFloatable(false); // Make the toolbar non-floatable
       fileToolkit.setFont(new Font("Dialog", Font.BOLD, 15));

       // Add buttons for different modes
       JButton defaultModeButton = new JButton("Default Mode");
       defaultModeButton.addActionListener(e -> {
           createNode2Mode = false;
           deleteMode = false;
           createBranch2Mode = false ; 
           firstNode2 = null;
           secondNode2 = null;

       });

       JButton createNode2Button = new JButton("Create Node2");
       createNode2Button.addActionListener(e -> {
           createNode2Mode = true;
           deleteMode = false;
           createBranch2Mode = false ;
           firstNode2 = null;
           secondNode2 = null;

       });

       JButton createBranch2Button = new JButton("Create Branch2");
       createBranch2Button.addActionListener(e -> {
           createNode2Mode = false;
           deleteMode = false;
           createBranch2Mode = true ; 
           firstNode2 = null;
           secondNode2 = null;

       });



       JButton deleteModeButton = new JButton("Delete Mode");
       deleteModeButton.addActionListener(e -> {
           deleteMode = true;
           createNode2Mode = false;

           firstNode2 = null;
           secondNode2 = null;

       });
       JButton saveButton = new JButton("Save");
       saveButton.addActionListener(this::saveData);
       saveButton.setFocusable(false);
       JButton openButton = new JButton("Open");
       openButton.addActionListener(this::openData);
       openButton.setFocusable(false);
       JButton clearButton = new JButton("Clear Canvas");
       clearButton.addActionListener(this::cleargraph);
       clearButton.setFocusable(false);
       JButton matrixButton = new JButton("Incidince Matrix");
       matrixButton.addActionListener(this::IncidinceMatrix);
       matrixButton.setFocusable(false);
       
       JButton simulate = new JButton("Simulate");
       simulate.addActionListener(this::simulateData);
       simulate.setFocusable(false);
       JToolBar simulateToolKit = new JToolBar() ; 
       simulateToolKit.setFloatable(false);
        tieset = new JRadioButton("Tie-set") ;
//       tieset.setFont(new Font("Arial", Font.BOLD, 14)); // NOI18N
        cutset = new JRadioButton("cut-set") ;
//       cutset.setFont(new Font("Arial", Font.BOLD, 14)); // NOI18N
       ButtonGroup  group = new ButtonGroup(); 
       group.add(tieset);
       group.add(cutset);
       simulateToolKit.add(new JLabel("select mode : ")) ; 
       simulateToolKit.add(tieset);
       simulateToolKit.add(new JLabel("  ")) ; 
       simulateToolKit.add(cutset);
       simulateToolKit.add(new JLabel("  ")) ;
       // -------------------------------------------------------
       fileToolkit.add(matrixButton);
       fileToolkit.add(openButton);
       fileToolkit.add(saveButton);
       JButton graphBriefButton = new JButton("Graph Brief");
       graphBriefButton.addActionListener(e -> {
           // Implement the functionality to display branch information here
           showGraphBrief();
       });
       graphBriefButton.setFocusable(false);

       fileToolkit.add(graphBriefButton);
       fileToolkit.add(clearButton) ;
       simulateToolKit.add(simulate) ; 
       JToolBar drawingToolkit = new JToolBar();
       drawingToolkit.setFloatable(false); // Make the toolbar non-floatable
//       JButton Simulate = new JButton("Simulate");
//       Simulate.addActionListener(this::openData);
       drawingToolkit.add(defaultModeButton);
       drawingToolkit.add(createNode2Button);
       drawingToolkit.add(createBranch2Button);
       
       drawingToolkit.add(deleteModeButton);
       
       JPanel toolkitsPanel = new JPanel();
       toolkitsPanel.setLayout(new BoxLayout(toolkitsPanel, BoxLayout.Y_AXIS));
       toolkitsPanel.add(drawingToolkit);
       toolkitsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical gap
       toolkitsPanel.add(fileToolkit);
       toolkitsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical gap
       toolkitsPanel.add(simulateToolKit) ;

       getContentPane().add(toolkitsPanel, BorderLayout.PAGE_START); // Add the panel to the top of the frame
        getContentPane().add(canvas);
//        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    }
    
    private void showGraphBrief() {
        // Implement the logic to gather and display branch information
        // For example, you can iterate through branches and build a message
        StringBuilder message = new StringBuilder("Graph Brief:\n\n");

        for (Branch2 branch : branches) {
            message.append("Branch2 Label: ").append(branch.getLabel() + " ==> "
            		+" R|G = " +branch.getComponetValue() + " ohm|S ").
            append(branch.getVSvalue() !=0 ? " ||  VSource = " + branch.getVSvalue() + " volt " : "" )
            .append(branch.getCSvalue() !=0 ? " || CSource = " + branch.getCSvalue() + " A " : "")
            .append(branch.VBranch2 !=null ? " || Branch2 Voltage = " + branch.VBranch2 + " volt " : "" )
            .append(branch.IBranch2 !=null ? " || Branch2 Current = " + branch.IBranch2 + " A " : "")
            .append("\n" ) ; 
            
            
            // Add more attributes as needed
            message.append("\n"); // Add a separator between branches
        }

        // Show the information in a JOptionPane
        JOptionPane.showMessageDialog(this, message.toString(), "Graph Brief Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void openData(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File("./graphs"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Serialized Data Files (*.ser)", "ser"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(fileChooser.getSelectedFile()))) {
                // Read the serialized objects
                ArrayList<Node2> loadedNode2s = (ArrayList<Node2>) ois.readObject();
                ArrayList<Branch2> loadedBranch2es = (ArrayList<Branch2>) ois.readObject();

                // Update the canvas with the loaded data
                nodes.clear();
                branches.clear();
                nodes.addAll(loadedNode2s);
                branches.addAll(loadedBranch2es);
                canvas.repaint();

                JOptionPane.showMessageDialog(this, "Data loaded successfully.", "Open", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException | ClassNotFoundException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error loading data.", "Open Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void simulateData(ActionEvent e) {
        // Ensure nodes and branches are not null
        if (nodes.isEmpty() || branches.isEmpty()) {
            // Handle the case where nodes or branches are not initialized
           JOptionPane.showMessageDialog(this, "draw or open graph" , "Error" , JOptionPane.ERROR_MESSAGE);
           return ; 
        }
        else if (!tieset.isSelected() && !cutset.isSelected()) {
        	JOptionPane.showMessageDialog(this, "Choose Mode" , "Error" , JOptionPane.ERROR_MESSAGE);
        	return ; 
        }
        	
        // Write node and branch information to a text file
        writeInfoToFile();
//        branches.get(1).setColor(Color.RED);
//        canvas.repaint();
        // Run Python script and capture output
        runPythonScript();
//        JOptionPane.showMessageDialog(this, "Data loaded successfully.", "Open", JOptionPane.INFORMATION_MESSAGE);
        
    }

    private void writeInfoToFile() {
        try (PrintWriter writer = new PrintWriter(new File("meta/graphInfo.txt"))) {
            // Write node information
            
        	writer.println("Node2s:");
            for (Node2 node : nodes) {
                // Assuming Node2 class has a toString() method
                writer.print(node.toString() + " ");
            }

            // Write branch information
            writer.println("\nBranch2es:");
            Collections.sort(branches) ; 
            for (Branch2 branch : branches) {
                // Assuming Branch2 class has a toString() method
                writer.println(branch.toString());
            }
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
    }
    private void runPythonScript() {
    	String pythonScriptPath = "src/gui/Cad.py" ;  
		String arg1 =  tieset.isSelected() ? "T" : "C" ;  
//			String arg2 =  jRadioButton1.isSelected() ? "P" :"H" ; 
//			String arg3 =  jTextField2.getText() ; 
//			String arg4 =   jComboBox3.getSelectedItem().toString();
    	 try {
	            // Build the command to execute the Python script
	            ProcessBuilder processBuilder = new ProcessBuilder("python", pythonScriptPath,arg1);

	            // Redirect standard error to standard output
	            processBuilder.redirectErrorStream(true);

	            // Start the process
	            Process process = processBuilder.start();

	            // Wait for the process to finish
	            int exitCode = process.waitFor();
	         // Print the output of the process (if any)
	            java.util.Scanner s = new java.util.Scanner(process.getInputStream()).useDelimiter("\\A");
	            String output = s.hasNext() ? s.next() : "";
//	            System.out.println("Python script output:\n" + output);
	            String[] parts = output.split("---") ; 
	            ArrayList<String> Treebranches = new ArrayList<String>(Arrays.asList(parts[0].strip().split(" ")));
	            
	            
	            for (Branch2 branch : branches) {
	            
	            		if(Treebranches.contains(branch.getLabel()))
	            			branch.setColor(Color.RED);
	            	}
	            canvas.repaint();
	            String[] brancheValues = parts[1].strip().split("\n") ;  
	            System.out.println(output);
	            for(int i =1 ; i<brancheValues.length ; i++) {
	            	
	            	branches.get(i-1).VBranch2 = Double.parseDouble( brancheValues[i].split(" ")[1].replaceAll("[\\[\\]]", "") ); 
	            	branches.get(i-1).IBranch2 = Double.parseDouble( brancheValues[i].split(" ")[2].replaceAll("[\\[\\]]", "") );
	            	
	            }
	            // Print the exit code
//	            System.out.println("Exit Code: " + exitCode);
	            if(exitCode==0) {
	            	
	            	 JOptionPane.showMessageDialog(null,  "       "+parts[1].strip(),"Successful Simulation",JOptionPane.INFORMATION_MESSAGE);
	        }
    	 }
		  catch (IOException | InterruptedException e) {
	            e.printStackTrace();
	        }
    }
    
    private void saveData(ActionEvent e) {
    	if(nodes.isEmpty() ) {
    		JOptionPane.showMessageDialog(this, "draw something" , "Error" , JOptionPane.ERROR_MESSAGE );
    		return ;
    	}
        JFileChooser folderChooser = new JFileChooser();
        folderChooser.setDialogTitle("Select Folder to Save Data");
        folderChooser.setCurrentDirectory(new File("."));
        folderChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int folderResult = folderChooser.showOpenDialog(this);

        if (folderResult == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = folderChooser.getSelectedFile();

            // Save .ser file
            saveSerializedData(selectedFolder);

            // Save screenshot
            saveCanvasScreenshot(selectedFolder);

            JOptionPane.showMessageDialog(this, "Data saved successfully.", "Save", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void saveSerializedData(File folder) {
        // Save .ser file
        File serFile = new File(folder, "graph.ser");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(serFile))) {
            oos.writeObject(nodes);
            oos.writeObject(branches);
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving data.", "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveCanvasScreenshot(File folder) {
        // Save screenshot of the canvas
        BufferedImage image = new BufferedImage(canvas.getWidth(), canvas.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        canvas.paint(g2d);
        g2d.dispose();

        File imageFile = new File(folder, "graph.png");

        try {
            ImageIO.write(image, "png", imageFile);
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving canvas screenshot.", "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }




    public ArrayList<Branch2> getBranch2s (){
    	return this.branches ;
    }
    private boolean isPointOnBranch2(int x, int y, Branch2 branch) {
        int startX = branch.getFromNode2().getCenterX();
        int startY = branch.getFromNode2().getCenterY();
        int endX = branch.getToNode2().getCenterX();
        int endY = branch.getToNode2().getCenterY();

        // Calculate the distance from the point to the line
     // Check if the point is close to the curve for parallel lines
        
            double distance = Math.sqrt(Math.pow(y-branch.getArrowCorrPoint().y ,2) + Math.pow(x-branch.getArrowCorrPoint().x,2) );

            return distance < 20; // You can adjust this threshold based on your preference
               }    

    private void createBranch2WithDialog() {
        // Custom dialog for creating branches
        JPanel branchPanel = new JPanel(new GridLayout(6, 2));

        // Components for branch properties
        JTextField labelField = new JTextField();
        JTextField componetField = new JTextField("0");
        JTextField voltageSourceField = new JTextField("0");
        JTextField currentSourceField = new JTextField("0");
        componetField.addFocusListener(new FocusListener() {
            @Override
			public void focusGained(FocusEvent e) {
            	if(componetField.getText().equals("0"))
            	componetField.setText("");
            }

            @Override
			public void focusLost(FocusEvent e) {
                // nothing
            }
        });
        voltageSourceField.addFocusListener(new FocusListener() {
            @Override
			public void focusGained(FocusEvent e) {
            	if(voltageSourceField.getText().equals("0"))
            	voltageSourceField.setText("");
            }

            @Override
			public void focusLost(FocusEvent e) {
                // nothing
            }
        });
        currentSourceField.addFocusListener(new FocusListener() {
            @Override
			public void focusGained(FocusEvent e) {
            	if(currentSourceField.getText().equals("0"))
            	currentSourceField.setText("");
            }

            @Override
			public void focusLost(FocusEvent e) {
                // nothing
            }
        });
        componetField.setEditable(false);
        voltageSourceField.setEditable(false);
        currentSourceField.setEditable(false);

        // Checkboxes for enabling/disabling fields
        JCheckBox componetCheckbox = new JCheckBox("Resistor/Siemens");
        JCheckBox voltageSourceCheckbox = new JCheckBox("Voltage Source");
        JCheckBox currentSourceCheckbox = new JCheckBox("Current Source");
        JRadioButton upCheckbox = new JRadioButton("Up");
        JRadioButton downCheckbox = new JRadioButton("Down");

        upCheckbox.setEnabled(false) ;
		downCheckbox.setEnabled(false) ;
        // Radio buttons for direction selection
        ButtonGroup group = new ButtonGroup();
        group.add(upCheckbox);
        group.add(downCheckbox);
        upCheckbox.setSelected(true);
        // Checkbox for parallel branch
        JCheckBox parallelCheckbox = new JCheckBox("Parallel");
        parallelCheckbox.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if (parallelCheckbox.isSelected()) {
					upCheckbox.setEnabled(true);
					downCheckbox.setEnabled(true);
				}
				else {

					upCheckbox.setEnabled(false) ;
					downCheckbox.setEnabled(false) ;

				}

			}
		});
        componetCheckbox.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if(!componetCheckbox.isSelected()) {
				componetField.setText("0");
				componetField.setEditable(false);
				}
				else
					componetField.setEditable(true);
			}
		});
 voltageSourceCheckbox.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if(!voltageSourceCheckbox.isSelected()) {
				voltageSourceField.setText("0");
				voltageSourceField.setEditable(false);
				}
				else
					voltageSourceField.setEditable(true);
			}
		});
 currentSourceCheckbox.addActionListener(new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			if(!currentSourceCheckbox.isSelected()) {
			currentSourceField.setText("0");
			currentSourceField.setEditable(false);
			}
			else
				currentSourceField.setEditable(true);
		}
	});
        // Create panels for organizing components
        JPanel labelPanel = new JPanel(new GridLayout(1, 2));
        labelPanel.add(new JLabel("Label:"));
        labelPanel.add(labelField);

        JPanel componetPanel = new JPanel(new GridLayout(1, 2));
        componetPanel.add(componetCheckbox);
        componetPanel.add(componetField);

        JPanel voltageSourcePanel = new JPanel(new GridLayout(1, 2));
        voltageSourcePanel.add(voltageSourceCheckbox);
        voltageSourcePanel.add(voltageSourceField);

        JPanel currentSourcePanel = new JPanel(new GridLayout(1, 2));
        currentSourcePanel.add(currentSourceCheckbox);
        currentSourcePanel.add(currentSourceField);

        JPanel directionPanel = new JPanel(new GridLayout(1, 3));
        directionPanel.add(parallelCheckbox);
        directionPanel.add(upCheckbox);
        directionPanel.add(downCheckbox);

        // Add panels to the main branchPanel
        branchPanel.add(labelPanel);
        branchPanel.add(componetPanel);
        branchPanel.add(voltageSourcePanel);
        branchPanel.add(currentSourcePanel);
        branchPanel.add(directionPanel);
        if (firstNode2.equals(secondNode2)) {
            // Branch2ing within the same node
            // Create a new branch with a different label and indicate if it's parallel
//            branches.add(new Branch2(firstNode2, secondNode2, label + (isParallel ? " (parallel)" : ""), componetValue, isParallel));
        	JOptionPane.showMessageDialog(null, "can't loop on the same node ","Error",JOptionPane.ERROR_MESSAGE);
        }
        else {
        int result = JOptionPane.showConfirmDialog(
                this, branchPanel, "Create Branch2", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
        	String label = labelField.getText();
        	String componet = componetCheckbox.isSelected()  ? componetField.getText().equals("") ? "0" : componetField.getText() : "0";
            String VS = voltageSourceCheckbox.isSelected() ? voltageSourceField.getText().equals("") ? "0" :  voltageSourceField.getText() : "0";
            String CS = currentSourceCheckbox.isSelected() ? currentSourceField.getText().equals("0") ? "0" :  currentSourceField.getText() : "0";
            //making sure the format are right
        	if(componet.equals("0") && VS.equals("0") && CS.equals("0"))
        		JOptionPane.showMessageDialog(null, "the branch should have at least one component","Error",JOptionPane.ERROR_MESSAGE);
        	else if (label.equals(""))
        		JOptionPane.showMessageDialog(null, "Enter label to recongnize the branch","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!componet.matches("\\d+"))
        		JOptionPane.showMessageDialog(null, "Resistor field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!VS.matches("-?\\d+"))
        		JOptionPane.showMessageDialog(null, "Voltage Source field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!CS.matches("-?\\d+"))
        		JOptionPane.showMessageDialog(null, "Current Source field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else {
            Integer componetValue = Integer.parseInt(componet) ;
            Integer VSvalue = Integer.parseInt(VS) ;
            Integer CSvalue = Integer.parseInt(CS) ;

            // Determine if it's a parallel branch
            boolean isParallel = parallelCheckbox.isSelected();
            if(!isParallel)
                // Create a new branch with the specified label and parallel status
                branches.add(new Branch2(firstNode2, secondNode2, label, componetValue , VSvalue , CSvalue));
            else
            	branches.add(new Branch2(firstNode2, secondNode2, label, componetValue,VSvalue , CSvalue, isParallel , upCheckbox.isSelected()));
            }

            canvas.repaint();
        }
    }
        }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AutomataEditor editor = new AutomataEditor();
            editor.setSize(new Dimension(1200,1000)) ;
            editor.setLocationRelativeTo(null);
            editor.setVisible(true);

        });
    }
	private void cleargraph(ActionEvent e) {
		branches.clear();
		nodes.clear();
		canvas.repaint();
	}

	private void IncidinceMatrix(ActionEvent actionevent1) {
		if(col==0)
            mer();
        else
           ChooseOperation();
            
	}
private void mer(){
    
    j = new JFrame("Matrix");
 
           JButton addMatrix = new JButton("Add Matrix");

    addMatrix.addActionListener(new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
       getDimension();
       if (col!=0)
    	   ChooseOperation();
        }
    }); 

  j.setLocationRelativeTo(null);

    JOptionPane.showConfirmDialog(j,addMatrix,"Matrix",JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE);
  
    }
    
   private void ChooseOperation ()
   {
       
       int temp;
       
       
       for(temp = 0; temp < choosePanel.length; temp++)
       {
           choosePanel [temp] = new JPanel ();
       }
       showMatrix = new JButton ("My Matrix");
       showMatrix.setPreferredSize(new Dimension(175,35));
       showMatrix.addActionListener(this::showMatrix);
       choosePanel[2].add(showMatrix);
       
       getBandC = new JButton ("Show B and C ");
       getBandC.setPreferredSize(new Dimension(175,35));
       getBandC.addActionListener(this::getBandC);
       choosePanel[2].add(getBandC);
       
       drawGraph = new JButton ("Draw Graph");
       drawGraph.setPreferredSize(new Dimension(175,35));
       drawGraph.addActionListener(this::drawGraph);
//       choosePanel[2].add(drawGraph);
       
      
        
      
       newMatrix = new JButton("New Matrix");
       newMatrix.setPreferredSize(new Dimension(275,35));
       newMatrix.addActionListener(this::NewMatrix);
       choosePanel[5].add(newMatrix);
        
        JOptionPane.showConfirmDialog(null, choosePanel, null,
              JOptionPane.CLOSED_OPTION , JOptionPane.PLAIN_MESSAGE);
        
   }
   private static void getDimension() 
   {
       j.setVisible(false);
     JTextField lField = new JTextField(3); //lenght field 
     JTextField wField = new JTextField(3); //col field
     
     //design input line
     JPanel choosePanel1 [] = new JPanel [2];
      choosePanel1 [0] = new JPanel();
      choosePanel1 [1] = new JPanel();
     choosePanel1[0].add(new JLabel("Enter Dimensitions") );
     choosePanel1[1].add(new JLabel("Rows:"));
     choosePanel1[1].add(lField);
     choosePanel1[1].add(Box.createHorizontalStrut(15)); // a spacer
     choosePanel1[1].add(new JLabel("Cols:"));
     choosePanel1[1].add(wField);
       
     result = JOptionPane.showConfirmDialog(null, choosePanel1, 
              null,JOptionPane.OK_CANCEL_OPTION, 
              JOptionPane.PLAIN_MESSAGE);
       
     //save last dimensions
     lastCol = col;
     lastRow = row;
     
     //ok option
      if(result == 0)
      {
        
        if(wField.getText().equals(""))
            col = 0;
        else if (lField.getText().equals(""))
        	row = 0 ; 
        else
        {
            if(isInt(wField.getText()))
            {
                col = Integer.parseInt(wField.getText());
            }
            else
            {
                JOptionPane.showMessageDialog(null, "Wrong Dimensions");
                col = lastCol;
                row = lastRow;
                return;
            }
           
            if(isInt(lField.getText()))
            {
                row = Integer.parseInt(lField.getText());
            }
            else
            {
                JOptionPane.showMessageDialog(null, "Wrong Dimensions");
                col = lastCol;
                row = lastRow;
                return;
            }
         
        }
      if(col < 1 || row < 1)
      {
          JOptionPane.showConfirmDialog(null, "You entered wrong dimensions", 
                  "Error",JOptionPane.PLAIN_MESSAGE);
          col  = lastCol;
          row = lastRow;
         
      }
      else
      {
          tempMatrix = myMatrix;
          myMatrix = new double [row][col];
           if(!setElements(myMatrix, "Fill your new matrix")) //filling the new matrix
           {
               //backup
               
               myMatrix = tempMatrix;
           }
      }
      }
      else if(result == 1)
      {
          col = lastCol;
          row = lastRow;
      }
    }//end get Dimension

private void showMatrix(ActionEvent actionevent1) {
	   showMatrix( myMatrix, "Your Matrix");
}

 private static void showMatrix(double [][] matrix, String title )
    {
        int temp, temp1;             
        
       JPanel choosePanel4 [] = new JPanel [matrix.length+1];
       choosePanel4[0] = new JPanel ();
       choosePanel4[0].add( new JLabel (title) );
   
       for(temp = 1; temp <= matrix.length; temp++)
       {
           choosePanel4[temp] = new JPanel();
           
           
           for(temp1 = 0; temp1 < matrix[0].length; temp1++)
           {
               if(matrix[temp-1][temp1] == -0)
               {
                  matrix[temp-1][temp1] = 0; 
               }
               choosePanel4[temp].add(new JLabel(""+ format.format(matrix[temp-1][temp1])));
               
               if(temp1 < matrix[0].length -1)
               {
               choosePanel4[temp].add(Box.createHorizontalStrut(15)); 
               }
               
           }
           
       }
       
    if(col == 0 || row == 0)
    {
        JOptionPane.showMessageDialog(null, "You haven't entered any matrix");
    }
    else
    {
    
    JOptionPane.showMessageDialog(null, choosePanel4, null, 
            JOptionPane.PLAIN_MESSAGE, null);
    }  
    }



private void getBandC(ActionEvent actionevent1) {
	
}

private void drawGraph(ActionEvent actionevent1) {
	
	for (int i = 0; i < myMatrix.length; i++) {
		for (int j = 0; j < myMatrix[0].length; j++) {
			
		}
	}
	
	
	
	   JOptionPane.getRootFrame().dispose(); // Close the JOptionPane	
}

private void NewMatrix(ActionEvent actionevent1) {
	getDimension();
}

private static boolean isInt (String str)
{
    int temp;
    if (str.length() == '0')
        return false;
    
    for(temp = 0; temp < str.length();temp++)
    {
        if(str.charAt(temp) != '+' && str.charAt(temp) != '-'
                && !Character.isDigit(str.charAt(temp)))
        {
            return false;
        }
    }
    return true;
}

 private static boolean isDouble (String str)
{
    int temp;
    if (str.length() == '0')
        return false;
    
    for(temp = 0; temp < str.length();temp++)
    {
        if(str.charAt(temp) != '+' && str.charAt(temp) != '-'
                && str.charAt(temp) != '.'
                && !Character.isDigit(str.charAt(temp))
                )
        {
            return false;
        }
    }
    return true;
}
 private static boolean setElements(double matrix [][], String title )
 {
     int temp, temp1;             //temprature variable
     String tempString;
     
    JPanel choosePanel2 [] = new JPanel [row+2];
    choosePanel2[0] = new JPanel();
    choosePanel2[0].add(new Label(title ));
    choosePanel2[choosePanel2.length-1] = new JPanel();
    choosePanel2[choosePanel2.length-1].add(new Label("consider space field as zeros"));
    inputField  = new JTextField [matrix.length][matrix[0].length];
     
    
    //lenght loop
    for(temp = 1; temp <= matrix.length; temp++)
    {
        choosePanel2[temp] = new JPanel();
        
        
        for(temp1 = 0; temp1 < matrix[0].length; temp1++)
        {
            inputField [temp-1][temp1] = new JTextField(3);
            choosePanel2[temp].add(inputField [temp-1][temp1]);
            
            if(temp1 < matrix[0].length -1)
            {
            choosePanel2[temp].add(Box.createHorizontalStrut(15)); // a spacer
            }
            
        }//end col loop
        
    }//end row loop
    
    result = JOptionPane.showConfirmDialog(null, choosePanel2, 
            null, JOptionPane.OK_OPTION, JOptionPane.PLAIN_MESSAGE);
  
   
   if(result == 0)
   {
       checkTextField(inputField);
    for(temp = 0; temp < matrix.length; temp++)
    {
     for(temp1 = 0; temp1 < matrix[0].length; temp1++)
         {
             tempString = inputField[temp][temp1].getText();
             
             
              if(isDouble(tempString))
             {
             matrix [temp][temp1] = Double.parseDouble(inputField[temp][temp1].getText());
             }
             else
             {
                 JOptionPane.showMessageDialog(null, "You entered wrong elements");
                 
                 //backup
                 col = lastCol;
                 row = lastRow;
                 
                 return false;
             }                      
         }
    }
    return true;
 }
   else
       return false;
 
   
 }//end get Inputs
 private static void checkTextField (JTextField field [][] )
 {
     for(int temp = 0; temp < field.length; temp++)
     {
         for(int temp1 = 0; temp1 < field[0].length; temp1++)
         {
             if(field[temp][temp1].getText().equals(""))
             field[temp][temp1].setText("0");
         }
     }
 }

}


