package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private JTable usersTable, coursesTable, reportsTable;
    private DefaultTableModel usersModel, coursesModel, reportsModel;

    private Color sidebarColor = new Color(30, 41, 59);
    private Color buttonColor = new Color(59, 130, 246);
    private Color hoverColor = new Color(37, 99, 235);
    private Color backgroundColor = new Color(241, 245, 249);

    // ===== DATABASE CONNECTION =====
    private Connection getConnection() throws Exception {
        String url = "jdbc:mysql://localhost:3306/elearning_db";
        String user = "root";
        String pass = "";
        return DriverManager.getConnection(url, user, pass);
    }

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(1300, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(backgroundColor);
        add(main);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(sidebarColor);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30,20,30,20));
        sidebar.setPreferredSize(new Dimension(230,0));

        JLabel logo = new JLabel("ADMIN");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createRigidArea(new Dimension(0,40)));

        JButton homeBtn = createSidebarButton("Home");
        JButton usersBtn = createSidebarButton("Users");
        JButton coursesBtn = createSidebarButton("Courses");
        JButton reportsBtn = createSidebarButton("Reports");

        sidebar.add(homeBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0,15)));
        sidebar.add(usersBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0,15)));
        sidebar.add(coursesBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0,15)));
        sidebar.add(reportsBtn);
        sidebar.add(Box.createVerticalGlue());

        main.add(sidebar, BorderLayout.WEST);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15,25,15,25));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(new Color(231, 76, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        main.add(cardPanel, BorderLayout.CENTER);

        JPanel homePanel = createContentPanel();
        homePanel.add(new JLabel("Welcome to Admin Dashboard", SwingConstants.CENTER), BorderLayout.CENTER);
        cardPanel.add(homePanel, "HOME");

        // ===== Users Table =====
        usersModel = new DefaultTableModel(new String[]{"ID","Email","Role"},0);
        usersTable = createStyledTable(usersModel);
        // Only use email and role for add/edit
        cardPanel.add(createModulePanel(usersTable, usersModel,"users",
                new String[]{"email","role"}),"USERS");

        // ===== Courses Table =====
        coursesModel = new DefaultTableModel(new String[]{"ID","Name","Code","Credits"},0);
        coursesTable = createStyledTable(coursesModel);
        cardPanel.add(createModulePanel(coursesTable, coursesModel,"courses",
                new String[]{"name","code","credits"}),"COURSES");

        // ===== Reports Table =====
        reportsModel = new DefaultTableModel(new String[]{"ID","Title","Description","Created"},0);
        reportsTable = createStyledTable(reportsModel);
        cardPanel.add(createModulePanel(reportsTable, reportsModel,"reports",
                new String[]{"title","description"}),"REPORTS");

        // ===== Button Actions =====
        homeBtn.addActionListener(e->cardLayout.show(cardPanel,"HOME"));
        usersBtn.addActionListener(e->cardLayout.show(cardPanel,"USERS"));
        coursesBtn.addActionListener(e->cardLayout.show(cardPanel,"COURSES"));
        reportsBtn.addActionListener(e->cardLayout.show(cardPanel,"REPORTS"));

        logoutBtn.addActionListener(e->{ dispose(); new Login(); });
    }

    private JPanel createContentPanel(){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(backgroundColor);
        panel.setBorder(new EmptyBorder(30,30,30,30));
        return panel;
    }

    private JTable createStyledTable(DefaultTableModel model){
        JTable table = new JTable(model);
        table.setRowHeight(28);
        return table;
    }

    private JButton createSidebarButton(String text){
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE,45));
        btn.setBackground(buttonColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(hoverColor); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(buttonColor); }
        });
        return btn;
    }

    private JButton createActionButton(String text){
        JButton btn = new JButton(text);
        btn.setBackground(buttonColor);
        btn.setForeground(Color.WHITE);
        return btn;
    }

    private JPanel createModulePanel(JTable table, DefaultTableModel model,
                                      String tableName, String[] fields){

        JPanel panel = createContentPanel();
        JPanel actions = new JPanel();

        JButton display = createActionButton("Display");
        JButton add = createActionButton("Add");
        JButton edit = createActionButton("Edit");
        JButton delete = createActionButton("Delete");
        JButton search = createActionButton("Search");
        JButton export = createActionButton("Export CSV");

        actions.add(display);
        actions.add(add);
        actions.add(edit);
        actions.add(delete);
        actions.add(search);
        actions.add(export);

        panel.add(actions, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        display.addActionListener(e->loadData(model,tableName));
        add.addActionListener(e->addData(model,tableName,fields));
        edit.addActionListener(e->editData(table,model,tableName,fields));
        delete.addActionListener(e->deleteData(table,model,tableName));
        search.addActionListener(e->searchData(model,tableName));
        export.addActionListener(e->exportCSV(model,tableName));

        return panel;
    }

    // ===== DATABASE METHODS =====

    private void loadData(DefaultTableModel model,String tableName){
        model.setRowCount(0);
        String query = "SELECT * FROM " + tableName;

        // Fix for users table: only select id, email, role to prevent swap
        if(tableName.equals("users")) {
            query = "SELECT id, email, role FROM users";
        }

        try(Connection con=getConnection();
            PreparedStatement ps=con.prepareStatement(query);
            ResultSet rs=ps.executeQuery()){

            ResultSetMetaData meta=rs.getMetaData();
            int col=meta.getColumnCount();

            while(rs.next()){
                Object[] row=new Object[col];
                for(int i=0;i<col;i++) row[i]=rs.getObject(i+1);
                model.addRow(row);
            }
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void addData(DefaultTableModel model,String tableName,String[] fields){
        JTextField[] inputs=new JTextField[fields.length];
        JPanel panel=new JPanel(new GridLayout(fields.length,2));
        for(int i=0;i<fields.length;i++){
            panel.add(new JLabel(fields[i]));
            inputs[i]=new JTextField();
            panel.add(inputs[i]);
        }
        if(JOptionPane.showConfirmDialog(this,panel,"Add",
                JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION) return;

        try(Connection con=getConnection()){
            StringBuilder q=new StringBuilder("INSERT INTO "+tableName+"(");
            for(String f:fields) q.append(f+",");

            q.deleteCharAt(q.length()-1);
            q.append(") VALUES(");
            for(int i=0;i<fields.length;i++) q.append("?,");

            q.deleteCharAt(q.length()-1);
            q.append(")");
            PreparedStatement ps=con.prepareStatement(q.toString());
            for(int i=0;i<fields.length;i++) ps.setString(i+1,inputs[i].getText());
            ps.executeUpdate();
            loadData(model,tableName);
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void editData(JTable table,DefaultTableModel model,String tableName,String[] fields){
        int row=table.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select row first"); return; }

        int id=((Number)model.getValueAt(row,0)).intValue();

        JTextField[] inputs=new JTextField[fields.length];
        JPanel panel=new JPanel(new GridLayout(fields.length,2));
        for(int i=0;i<fields.length;i++){
            panel.add(new JLabel(fields[i]));
            inputs[i]=new JTextField(model.getValueAt(row,i+1).toString());
            panel.add(inputs[i]);
        }

        if(JOptionPane.showConfirmDialog(this,panel,"Edit",
                JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;

        try(Connection con=getConnection()){
            StringBuilder q=new StringBuilder("UPDATE "+tableName+" SET ");
            for(String f:fields) q.append(f+"=?,");

            q.deleteCharAt(q.length()-1);
            q.append(" WHERE id=?");
            PreparedStatement ps=con.prepareStatement(q.toString());
            for(int i=0;i<fields.length;i++) ps.setString(i+1,inputs[i].getText());
            ps.setInt(fields.length+1,id);
            ps.executeUpdate();
            loadData(model,tableName);
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void deleteData(JTable table,DefaultTableModel model,String tableName){
        int row=table.getSelectedRow();
        if(row==-1){ JOptionPane.showMessageDialog(this,"Select row first"); return; }

        int id=((Number)model.getValueAt(row,0)).intValue();

        try(Connection con=getConnection()){
            PreparedStatement ps=con.prepareStatement("DELETE FROM "+tableName+" WHERE id=?");
            ps.setInt(1,id);
            ps.executeUpdate();
            loadData(model,tableName);
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void searchData(DefaultTableModel model,String tableName){
        String key=JOptionPane.showInputDialog(this,"Search");
        if(key==null||key.isEmpty())return;

        model.setRowCount(0);
        try(Connection con=getConnection()){
            PreparedStatement ps=con.prepareStatement(
                    "SELECT * FROM "+tableName+" WHERE CONCAT_WS('',id,email,name,title,code,role) LIKE ?");
            ps.setString(1,"%"+key+"%");
            ResultSet rs=ps.executeQuery();

            ResultSetMetaData meta=rs.getMetaData();
            int col=meta.getColumnCount();
            while(rs.next()){
                Object[] row=new Object[col];
                for(int i=0;i<col;i++) row[i]=rs.getObject(i+1);
                model.addRow(row);
            }
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }

    private void exportCSV(DefaultTableModel model,String tableName){
        try{
            FileWriter writer=new FileWriter(tableName+".csv");
            for(int i=0;i<model.getColumnCount();i++)
                writer.write(model.getColumnName(i)+",");
            writer.write("\n");

            for(int i=0;i<model.getRowCount();i++){
                for(int j=0;j<model.getColumnCount();j++)
                    writer.write(model.getValueAt(i,j)+",");
                writer.write("\n");
            }
            writer.close();
            JOptionPane.showMessageDialog(this,"Exported Successfully");
        }catch(Exception ex){ JOptionPane.showMessageDialog(this,ex.getMessage());}
    }
}