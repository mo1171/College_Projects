package gui;



import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
class Node implements Serializable  {
    private static final long serialVersionUID = 1L;

	@Override
	public String toString() {
		return label +"";
	}

	private int x, y;
    private  int label ;
    private static int cnt = 0 ;
    private final int diameter = 16;

    public Node(int x, int y ) {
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

class Branch implements Serializable ,Comparable<Branch> {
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
		return label + " " + fromNode + " " + toNode + " " + componetValue + " " + VSvalue + " " + CSvalue  ; 
	}

	private Node fromNode;
    Node getFromNode() {
		return fromNode;
	}
	Node getToNode() {
		return toNode;
	}

	private Node toNode;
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
    public Double VBranch = null ;
    public Double IBranch = null ; 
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
	public Branch(Node fromNode, Node toNode, String label,Integer componetValue , Integer VSvalue , Integer CSvalue ) {
        this(fromNode, toNode, label, componetValue,VSvalue, CSvalue, false,false) ;
    }
    public Branch(Node fromNode, Node toNode, String label,Integer componetValue, Integer VSvalue , Integer CSvalue, boolean isParallel,boolean up) {
        this.fromNode = fromNode;
        this.toNode = toNode;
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
        if (fromNode == null || toNode == null) {
            return; // Exit early if either node is null
        }

        int startX = fromNode.getCenterX();
        int startY = fromNode.getCenterY();
        int endX = toNode.getCenterX();
        int endY = toNode.getCenterY();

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
    public int compareTo(Branch other) {
        // Compare branches based on their labels
        return this.label.compareTo(other.label);
    }


}

public class AutomataEditor extends JFrame {
	

    private static final long serialVersionUID = 1L;
	private JPanel canvas;
    private ArrayList<Node> nodes;
    private ArrayList<Branch> branches;
    private Node firstNode;
    private Node secondNode;
    private boolean createNodeMode;
    private boolean createBranchMode ;
    private boolean deleteMode  ;
    private JRadioButton tieset ; 
    private JRadioButton cutset ;
    private JTextField treepath;
    private JToggleButton onOffButton ; 
    public AutomataEditor() {
        setTitle("Automata Editor");
        setSize(600, 400);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        nodes = new ArrayList<>();
        branches = new ArrayList<>();
        createNodeMode = false; // Initially in default mode
        deleteMode =  false;
        createBranchMode = false ;
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }

        canvas = new JPanel() {
        	private static final long serialVersionUID = 1L;

			@Override
        	protected void paintComponent(Graphics g) {
        	    super.paintComponent(g);
        	    drawGrid(g);
        	    Graphics2D g2d = (Graphics2D) g;

        	    // Set a thicker line
        	    g2d.setStroke(new BasicStroke(3));

        	    for (Branch branch : branches) {
        	        branch.draw(g2d);
        	    }

        	    // Drawing existing nodes
        	    for (Node node : nodes) {
        	        node.draw(g);
        	    }

        	    // Drawing a branch line if the second node is selected
        	    if (firstNode != null && secondNode != null) {
        	        g.setColor(Color.black);
        	        g.drawLine(firstNode.getCenterX(), firstNode.getCenterY(), secondNode.getCenterX(), secondNode.getCenterY());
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
                    for (Node node : nodes) {
                        if (node.isInside(e.getX(), e.getY())) {
                            // Remove the node and any associated branches
                            nodes.remove(node);
                            branches.removeIf(branch -> branch.getFromNode() == node || branch.getToNode() == node);
                            canvas.repaint();
                            return;
                        }
                    }

                    for (Branch branch : branches) {
                        // Check if the click is on a branch
                        if (isPointOnBranch(e.getX(), e.getY(), branch)) {
                            branches.remove(branch);
                            canvas.repaint();
                            return;
                        }
                    }
            	}
                    else if (createNodeMode) {
                    Node newNode = new Node(e.getX(), e.getY());
                    nodes.add(newNode);
                    canvas.repaint();
                } else if(createBranchMode) {
                    for (Node node : nodes) {
                        if (node.isInside(e.getX(), e.getY())) {
                            if (firstNode == null) {
                                firstNode = node;
                            } else {
                                secondNode = node;
                                createBranchWithDialog();
                                canvas.repaint();
                                firstNode = null;
                                secondNode = null;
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
                if (!createNodeMode && firstNode != null) {
                    secondNode = null;
                    canvas.repaint();
                }
            }
        });
       
       
       JToolBar fileToolkit = new JToolBar();
       fileToolkit.setFloatable(false); // Make the toolbar non-floatable
       fileToolkit.setFont(new Font("Dialog", Font.BOLD, 15));

       // Add buttons for different modes
       JButton defaultModeButton = new JButton("Default Mode");
       defaultModeButton.addActionListener(e -> {
           createNodeMode = false;
           deleteMode = false;
           createBranchMode = false ; 
           firstNode = null;
           secondNode = null;

       });

       JButton createNodeButton = new JButton("Create Node");
       createNodeButton.addActionListener(e -> {
           createNodeMode = true;
           deleteMode = false;
           createBranchMode = false ;
           firstNode = null;
           secondNode = null;

       });

       JButton createBranchButton = new JButton("Create Branch");
       createBranchButton.addActionListener(e -> {
           createNodeMode = false;
           deleteMode = false;
           createBranchMode = true ; 
           firstNode = null;
           secondNode = null;

       });

     onOffButton = new JToggleButton("on");
       // Add an ActionListener to handle button clicks
       onOffButton.addActionListener(new ActionListener() {
           @Override
           public void actionPerformed(ActionEvent e) {
               // Code to be executed when the button is clicked
        	   if (onOffButton.isSelected()) {
                   onOffButton.setText("off");
                   treepath.setVisible(true);
                   
               } else {
                   onOffButton.setText("on");
                   treepath.setVisible(false);
                   
               }
           }
       });

       // Add the button to the JFrame
       


       JButton deleteModeButton = new JButton("Delete Mode");
       deleteModeButton.addActionListener(e -> {
           deleteMode = true;
           createNodeMode = false;

           firstNode = null;
           secondNode = null;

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
       
       JButton simulate = new JButton("Simulate");
       simulate.addActionListener(this::simulateData);
       simulate.setFocusable(false);
       JToolBar simulateToolKit = new JToolBar() ; 
       JToolBar ChooseToolKit = new JToolBar() ;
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
       ChooseToolKit.add(new JLabel("Auto tree detect :  ")) ;
       ChooseToolKit.add(onOffButton) ; 
       ChooseToolKit.add(new JLabel("  ")) ;
       treepath = new JTextField();
       treepath.setVisible(false);
       ChooseToolKit.add(treepath);
       treepath.setColumns(10);
       ChooseToolKit.add(new JLabel("  ")) ;
       // -------------------------------------------------------
       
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
       drawingToolkit.add(createNodeButton);
       drawingToolkit.add(createBranchButton);
       
       drawingToolkit.add(deleteModeButton);
       
       JPanel toolkitsPanel = new JPanel();
       toolkitsPanel.setLayout(new BoxLayout(toolkitsPanel, BoxLayout.Y_AXIS));
       toolkitsPanel.add(drawingToolkit);
       toolkitsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical gap
       toolkitsPanel.add(fileToolkit);
       toolkitsPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Vertical gap
       toolkitsPanel.add(simulateToolKit) ;
       toolkitsPanel.add(ChooseToolKit) ; 
       getContentPane().add(toolkitsPanel, BorderLayout.PAGE_START); // Add the panel to the top of the frame
        getContentPane().add(canvas);
//        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    }
    
    private void showGraphBrief() {
        // Implement the logic to gather and display branch information
        // For example, you can iterate through branches and build a message
        StringBuilder message = new StringBuilder("Graph Brief:\n\n");

        for (Branch branch : branches) {
            message.append("Branch Label: ").append(branch.getLabel() + " ==> "
            		+" R|G = " +branch.getComponetValue() + " ohm|S ").
            append(branch.getVSvalue() !=0 ? " ||  VSource = " + branch.getVSvalue() + " volt " : "" )
            .append(branch.getCSvalue() !=0 ? " || CSource = " + branch.getCSvalue() + " A " : "")
            .append(branch.VBranch !=null ? " || Branch Voltage = " + branch.VBranch + " volt " : "" )
            .append(branch.IBranch !=null ? " || Branch Current = " + branch.IBranch + " A " : "")
            .append("\n" ) ; 
            
            
            // Add more attributes as needed
            message.append("\n"); // Add a separator between branches
        }

        // Show the information in a JOptionPane
        int result = JOptionPane.showConfirmDialog(this, message.toString(), "Graph Brief Information... want Matrices? ", JOptionPane.OK_CANCEL_OPTION);
        if(result == JOptionPane.OK_OPTION) {
        	try {
                // Replace "your_text_file.txt" with the path to your text file
                File fileToOpen = new File("/home/mo2men/Documents/eclipse-workspace/CircuitGraph/meta/output.txt");

                if (Desktop.isDesktopSupported() && fileToOpen.exists()) {
                    Desktop.getDesktop().open(fileToOpen);
                } else {
                    System.out.println("Desktop not supported or file doesn't exist.");
                }
            } catch (IOException e1) {
                e1.printStackTrace();
            }

        }
        
    }

    private void openData(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File("/home/mo2men/Documents/eclipse-workspace/CircuitGraph/graphs"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Serialized Data Files (*.ser)", "ser"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(fileChooser.getSelectedFile()))) {
                // Read the serialized objects
                @SuppressWarnings("unchecked")
				ArrayList<Node> loadedNodes = (ArrayList<Node>) ois.readObject();
                @SuppressWarnings("unchecked")
				ArrayList<Branch> loadedBranches = (ArrayList<Branch>) ois.readObject();

                // Update the canvas with the loaded data
                nodes.clear();
                branches.clear();
                nodes.addAll(loadedNodes);
                branches.addAll(loadedBranches);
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
        for (Branch branch : branches) {
            
    		
    			branch.setColor(Color.BLACK);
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
        try (PrintWriter writer = new PrintWriter(new File("/home/mo2men/Documents/eclipse-workspace/CircuitGraph/meta/graphInfo.txt"))) {
            // Write node information
            
        	writer.println("Nodes:");
            for (Node node : nodes) {
                // Assuming Node class has a toString() method
                writer.print(node.toString() + " ");
            }

            // Write branch information
            writer.println("\nBranches:");
            Collections.sort(branches) ; 
            for (Branch branch : branches) {
                // Assuming Branch class has a toString() method
                writer.println(branch.toString());
            }
        } catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
    }
    private void runPythonScript() {
    	String pythonScriptPath = "/home/mo2men/Documents/eclipse-workspace/CircuitGraph/src/gui/Cad.py" ;  
		String arg1 =  tieset.isSelected() ? "T" : "C" ;  
			String arg2 =  onOffButton.isSelected() ? "off"+treepath.getText().toString() :"on" ; 
//			String arg3 =  jTextField2.getText() ; 
//			String arg4 =   jComboBox3.getSelectedItem().toString();
    	 try {
	            // Build the command to execute the Python script
	            ProcessBuilder processBuilder = new ProcessBuilder("python", pythonScriptPath,arg1 , arg2);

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
	            
	            
	            for (Branch branch : branches) {
	            
	            		if(Treebranches.contains(branch.getLabel()))
	            			branch.setColor(Color.RED);
	            	}
	            canvas.repaint();
	            System.out.println(parts[0]);
	            System.out.println(parts[1]);
	            String[] brancheValues = parts[1].strip().split("\n") ;  
//	            System.out.println(output);
	            for(int i =1 ; i<brancheValues.length ; i++) {
	            	
	            	branches.get(i-1).VBranch = Double.parseDouble( brancheValues[i].split(" ")[1].replaceAll("[\\[\\]]", "") ); 
	            	branches.get(i-1).IBranch = Double.parseDouble( brancheValues[i].split(" ")[2].replaceAll("[\\[\\]]", "") );
	            	
	            }
	            // Print the exit code
//	            System.out.println("Exit Code: " + exitCode);
	            if(exitCode==0) {
	            	
	            	JOptionPane.showMessageDialog(null,  "       "+parts[1].strip(),"Successful Simulation.. Want matrices",JOptionPane.INFORMATION_MESSAGE);
	            	 

	            	 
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
        folderChooser.setCurrentDirectory(new File("/home/mo2men/Documents/eclipse-workspace/CircuitGraph/graphs"));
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




    public ArrayList<Branch> getBranchs (){
    	return this.branches ;
    }
    private boolean isPointOnBranch(int x, int y, Branch branch) {
        
        // Calculate the distance from the point to the line
     // Check if the point is close to the curve for parallel lines
        
            double distance = Math.sqrt(Math.pow(y-branch.getArrowCorrPoint().y ,2) + Math.pow(x-branch.getArrowCorrPoint().x,2) );

            return distance < 20; // You can adjust this threshold based on your preference
               }    

    private void createBranchWithDialog() {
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
        if (firstNode.equals(secondNode)) {
            // Branching within the same node
            // Create a new branch with a different label and indicate if it's parallel
//            branches.add(new Branch(firstNode, secondNode, label + (isParallel ? " (parallel)" : ""), componetValue, isParallel));
        	JOptionPane.showMessageDialog(null, "can't loop on the same node ","Error",JOptionPane.ERROR_MESSAGE);
        }
        else {
        int result = JOptionPane.showConfirmDialog(
                this, branchPanel, "Create Branch", JOptionPane.OK_CANCEL_OPTION);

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
                branches.add(new Branch(firstNode, secondNode, label, componetValue , VSvalue , CSvalue));
            else
            	branches.add(new Branch(firstNode, secondNode, label, componetValue,VSvalue , CSvalue, isParallel , upCheckbox.isSelected()));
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
}
