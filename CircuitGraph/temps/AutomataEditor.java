package design;



import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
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
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;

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
class Node implements Serializable {
    private static final long serialVersionUID = 1L;

	@Override
	public String toString() {
		return "Node [label=" + label + "]";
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

class Branch implements Serializable  {
    private static final long serialVersionUID = 1L;
	@Override
	public String toString() {
		return "Branch [fromNode=" + fromNode + ", toNode=" + toNode + ", label=" + label + ", resistorValue="
				+ componetValue + ", VSvalue=" + VSvalue + ", CSvalue=" + CSvalue + ", isParallel=" + isParallel
				+ ", up=" + up + "]";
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
    private Integer componetValue;
    private Integer VSvalue ;
    private Integer CSvalue ;
    private boolean isParallel;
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



        g2d.setColor(Color.BLACK);
        g2d.draw(curve);

        // Draw arrow at the end of the curve
        int factor = 75 ;
        if (Math.abs(endX - startX) > Math.abs(endY - startY)) {
        	arrowCorrPoint = drawLabelAndArrowOnCurve(g2d, startX,up ? startY-(distance-factor) :startY+(distance-factor)
        		,endX ,up ?  endY-(distance-factor) :endY+(distance-factor) );
        }
        else {
        	arrowCorrPoint = drawLabelAndArrowOnCurve(g2d, up ? startX-(distance-factor) :startX+(distance-factor),startY
            		,up ?  endX-(distance-factor) :endX+(distance-factor)  ,endY);
        }
        // Draw label on the curve

    }



    private Point drawLabelAndArrowOnCurve(Graphics2D g2d, int  startX,int startY, int endX,int endY) {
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
        Font labelFont = new Font("Arial", Font.BOLD, 18);  // Set your desired font and size
        g2d.setFont(labelFont);
        g2d.drawString(label, midX, midY-20);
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


        	}
        else {
            // Draw regular line
            g2d.setColor(Color.BLACK);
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

            // Draw arrowhead
            GeneralPath arrowHead = new GeneralPath();
            arrowHead.moveTo(midX, midY);
            arrowHead.lineTo(arrowX1, arrowY1);
            arrowHead.lineTo(arrowX2, arrowY2);
            arrowHead.closePath();

            g2d.fill(arrowHead);
            Font labelFont = new Font("Arial", Font.BOLD, 18);  // Set your desired font and size
            g2d.setFont(labelFont);
            g2d.drawString(label, (startX + endX) / 2, (startY + endY) / 2 -20);
        }


    }

    private double angle(int x1, int y1, int x2, int y2) {
        return Math.atan2(y2 - y1, x2 - x1);
    }


}

public class AutomataEditor extends JFrame {
    private JPanel canvas;
    private ArrayList<Node> nodes;
    private ArrayList<Branch> branches;
    private Node firstNode;
    private Node secondNode;
    private boolean createNodeMode;
    private boolean createBranchMode ;
    private boolean deleteMode  ;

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
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Set a thicker line
                g2d.setStroke(new BasicStroke(3));
                super.paintComponent(g);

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
        ImageIcon deleteIcon = new ImageIcon("Untitled.png");
        Image cursorImage = deleteIcon.getImage();
       var deleteCursor = Toolkit.getDefaultToolkit().createCustomCursor(cursorImage, new Point(0, 0), "deleteCursor");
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
       fileToolkit.add(openButton);
       fileToolkit.add(saveButton);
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

       getContentPane().add(toolkitsPanel, BorderLayout.PAGE_START); // Add the panel to the top of the frame
        getContentPane().add(canvas);
//        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    }
    private void openData(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File("."));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Serialized Data Files (*.ser)", "ser"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(fileChooser.getSelectedFile()))) {
                // Read the serialized objects
                ArrayList<Node> loadedNodes = (ArrayList<Node>) ois.readObject();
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

    private void saveData(ActionEvent e) {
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




    public ArrayList<Branch> getBranchs (){
    	return this.branches ;
    }
    private boolean isPointOnBranch(int x, int y, Branch branch) {
        int startX = branch.getFromNode().getCenterX();
        int startY = branch.getFromNode().getCenterY();
        int endX = branch.getToNode().getCenterX();
        int endY = branch.getToNode().getCenterY();

        // Calculate the distance from the point to the line
     // Check if the point is close to the curve for parallel lines
        if (branch.isParallel()) {
            double distance = Math.sqrt(Math.pow(y-branch.getArrowCorrPoint().y ,2) + Math.pow(x-branch.getArrowCorrPoint().x,2) );

            return distance < 20; // You can adjust this threshold based on your preference
        } else {
            // Check if the point is close to the straight line for non-parallel lines
            double distance = Math.abs((endX - startX) * (startY - y) - (startX - x) * (endY - startY))
                    / Math.sqrt(Math.pow(endX - startX, 2) + Math.pow(endY - startY, 2));

            return distance < 20; // You can adjust this threshold based on your preference
        }    }

    private void createBranchWithDialog() {
        // Custom dialog for creating branches
        JPanel branchPanel = new JPanel(new GridLayout(6, 2));

        // Components for branch properties
        JTextField labelField = new JTextField();
        JTextField resistorField = new JTextField("0");
        JTextField voltageSourceField = new JTextField("0");
        JTextField currentSourceField = new JTextField("0");
        resistorField.addFocusListener(new FocusListener() {
            @Override
			public void focusGained(FocusEvent e) {
            	if(resistorField.getText().equals("0"))
            	resistorField.setText("");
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
        resistorField.setEditable(false);
        voltageSourceField.setEditable(false);
        currentSourceField.setEditable(false);

        // Checkboxes for enabling/disabling fields
        JCheckBox resistorCheckbox = new JCheckBox("Resistor");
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
        resistorCheckbox.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				if(!resistorCheckbox.isSelected()) {
				resistorField.setText("0");
				resistorField.setEditable(false);
				}
				else
					resistorField.setEditable(true);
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

        JPanel resistorPanel = new JPanel(new GridLayout(1, 2));
        resistorPanel.add(resistorCheckbox);
        resistorPanel.add(resistorField);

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
        branchPanel.add(resistorPanel);
        branchPanel.add(voltageSourcePanel);
        branchPanel.add(currentSourcePanel);
        branchPanel.add(directionPanel);
        if (firstNode.equals(secondNode)) {
            // Branching within the same node
            // Create a new branch with a different label and indicate if it's parallel
//            branches.add(new Branch(firstNode, secondNode, label + (isParallel ? " (parallel)" : ""), resistorValue, isParallel));
        	JOptionPane.showMessageDialog(null, "can't loop on the same node ","Error",JOptionPane.ERROR_MESSAGE);
        }
        else {
        int result = JOptionPane.showConfirmDialog(
                this, branchPanel, "Create Branch", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
        	String label = labelField.getText();
        	String resistor = resistorCheckbox.isSelected()  ? resistorField.getText().equals("") ? "0" : resistorField.getText() : "0";
            String VS = voltageSourceCheckbox.isSelected() ? voltageSourceField.getText().equals("") ? "0" :  voltageSourceField.getText() : "0";
            String CS = currentSourceCheckbox.isSelected() ? currentSourceField.getText().equals("0") ? "0" :  currentSourceField.getText() : "0";
            //making sure the format are right
        	if(resistor.equals("0") && VS.equals("0") && CS.equals("0"))
        		JOptionPane.showMessageDialog(null, "the branch should have at least one component","Error",JOptionPane.ERROR_MESSAGE);
        	else if (label.equals(""))
        		JOptionPane.showMessageDialog(null, "Enter label to recongnize the branch","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!resistor.matches("\\d+"))
        		JOptionPane.showMessageDialog(null, "Resistor field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!VS.matches("\\d+"))
        		JOptionPane.showMessageDialog(null, "Voltage Source field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else if (!CS.matches("\\d+"))
        		JOptionPane.showMessageDialog(null, "Current Source field has characters","Error",JOptionPane.ERROR_MESSAGE);
        	else {
            Integer resistorValue = Integer.parseInt(resistor) ;
            Integer VSvalue = Integer.parseInt(resistor) ;
            Integer CSvalue = Integer.parseInt(resistor) ;

            // Determine if it's a parallel branch
            boolean isParallel = parallelCheckbox.isSelected();
            if(!isParallel)
                // Create a new branch with the specified label and parallel status
                branches.add(new Branch(firstNode, secondNode, label, resistorValue , VSvalue , CSvalue));
            else
            	branches.add(new Branch(firstNode, secondNode, label, resistorValue,VSvalue , CSvalue, isParallel , upCheckbox.isSelected()));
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
}
