package com.ecobank.cardlinkingprimeapi.cardmanagerpostcard;

import java.io.FileInputStream;
// import java.io.OutputStream;
import java.io.PrintStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.Timer;
import java.util.TimerTask;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServiceUtilOld {
    private static ServiceUtilOld service;
    private static String oracleUser;
    private static String oraclePassword;
    private static String oracleURL;
    private static String fepserverName;
    private static String fepportNumber;
    private static String fepdatabaseName;
    private static String fepuserName;
    private static String feppassword;
    private static String propsPath = "C:\\cardInstanceService\\MasterCardutility.properties";
    private Properties props;
    FileInputStream in;
    private static String encryptionKey;
    private static String fepQuery;
    private static String tableName;
    private static Long interval;

    static {
        final SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss:SSS");
        PrintStream newOut = new PrintStream(System.out) {
            public void print(String string) {
                String text = df.format(new Date()) + "\t" + string;
                super.print(text);
            }

            public void println(String string) {
                print(string);
                println();
            }
        };
        System.setOut(newOut);
    }

    private ServiceUtilOld() {
        this.props = new Properties();
        this.in = null;
    }

    public static void init() throws Exception {
        if (ServiceUtilOld.service == null) {
            ServiceUtilOld.service = new ServiceUtilOld();
            Properties props = new Properties();
            FileInputStream in = null;
            in = new FileInputStream(propsPath);
            props.load(in);
            oracleUser = props.getProperty("ORACLE_USER");
            oraclePassword = props.getProperty("ORACLE_PASSWORD");
            oracleURL = props.getProperty("ORACLE_URL");
            fepserverName = props.getProperty("FEP_SERVER");
            fepportNumber = props.getProperty("FEP_PORT");
            fepdatabaseName = props.getProperty("FEP_DATABASE");
            fepuserName = props.getProperty("FEP_USER");
            feppassword = props.getProperty("FEP_PASSWORD");
            interval = Long.valueOf(Long.parseLong(props.getProperty("service.execute.interval")));
            encryptionKey = props.getProperty("ENCRYPTION_KEY");
            fepQuery = props.getProperty("FEP_QUERY");
            tableName = props.getProperty("TABLE_NAME");
            System.out.println("fepQuery  " + fepQuery);
            System.out.println("tableName  " + tableName);
            System.out.println("interval    " + interval);
            System.out.println("oracleURL    " + oracleURL);
            System.out.println("fepserverName    " + fepserverName);
            System.out.println("fepdatabaseName    " + fepdatabaseName);
        }
        ServiceUtilOld service = ServiceUtilOld.service;
        startServices();
    }

    private static void startServices() {
        Timer timer = new Timer();
        timer.schedule(new PostFEPRequestsTask(), 0L, interval.longValue() * 60000L);
    }

    private static class PostFEPRequestsTask extends TimerTask {
        boolean isExecuting = false;

        public void run() {
            try {
                if (this.isExecuting) return;
                this.isExecuting = true;
                ServiceUtilOld.postFEPRequests();
                this.isExecuting = false;
            } catch (Exception ex) {
                ex.printStackTrace();
                this.isExecuting = false;
            }
        }

        private PostFEPRequestsTask() {
        }
    }

    public static Connection pickPostcardConnection() {
        Connection conn = null;
        String url = "jdbc:sqlserver://";
        String driverClassName = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
        String selectMethod = "Direct";
        String connString = "jdbc:sqlserver://" + fepserverName + ":" + fepportNumber + ";databaseName=" + fepdatabaseName + ";SelectMethod=" + "Direct" + ";";
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(connString, fepuserName, feppassword);
            if (conn != null) {
                System.out.println("Postcard Connection Successful!");
            } else {
                System.out.println("Connection Wasnt Successful!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error Trace in getConnection() : " + e.getMessage());
        }
        return conn;
    }

    public static Connection pickConnection() {
        Connection conn = null;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(oracleURL, oracleUser, oraclePassword);
            if (conn != null) {
                System.out.println("Oracle Connection Successful!");
            } else {
                System.out.println("Connection Wasnt Successful!");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error Trace in getConnection() : " + e.getMessage());
        }
        return conn;
    }

    private static synchronized void postFEPRequests() {
        Statement stmt = null;
        Statement stmt2 = null;
        Statement stmt3 = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Connection localConn = null;
        Connection postCardConn = null;
        boolean success = false;
        ResultSet rs2 = null;
        try {
            postCardConn = pickPostcardConnection();
            localConn = pickConnection();
            String pcAccounts = "pc_accounts_1_a";
            String pcCardAccounts = "pc_card_accounts_1_a";
            String pcCards = "pc_cards_1_a";
            String pcCustomer = "pc_customers_1_a";
            int qualifier = 1;
            String pan1 = null;
            System.out.println("fepQuery    " + fepQuery);
            stmt2 = localConn.createStatement();
            rs = stmt2.executeQuery(fepQuery);
            while (rs.next()) {
                try {
                    String pan2 = rs.getString("PAN");
                    if (pan2 != null) pan1 = PanDecryption(localConn, pan2, encryptionKey);
                    String pan3 = pan1.substring(0, 6) + "*******" + pan1.substring(13);
                    System.out.println("pan2    " + pan3);
                    String foracid = rs.getString("FORACID");
                    String acctType = rs.getString("ACCT_TYPE");
                    String expiry = rs.getString("EXPRY_DATE");
                    String firstName = rs.getString("FIRST_NAME");
                    String lastName = rs.getString("LAST_NAME");
                    String nameOnCard = rs.getString("AC_DESC");
                    String internalCustID = rs.getString("INTERNAL_CUST_ID");
                    String accountClass = rs.getString("ACCOUNT_CLASS");
                    accountClass = accountClass.trim().toUpperCase();
                    if (accountClass.equalsIgnoreCase("GHSMIP")) acctType = "10";
                    String postcardalias = rs.getString("POSTCARD_ALIAS");
                    String tablenamereq = rs.getString("TABLENAME");
                    postCardConn.setAutoCommit(false);
                    stmt = postCardConn.createStatement();
                    rs2 = stmt.executeQuery("select isnull(max(seq_nr), '001') from pc_cards_" + postcardalias + "_a where pan = '" + pan1 + "'");
                    rs2.next();
                    String seq = rs2.getString(1);
                    rs2.close();
                    String sql5 = " select count(*) from pc_card_accounts_" + postcardalias + "_a where pan ='" + pan1 + "'";
                    System.out.println("sql5    " + sql5);
                    boolean panExists = false;
                    rs2 = stmt.executeQuery(sql5);
                    rs2.next();
                    if (rs2.getInt(1) > 0) {
                        panExists = true;
                        success = true;
                    }
                    if (!panExists) {
                        String insert2 = "insert into pc_card_accounts_" + postcardalias + "_a values(" + postcardalias + ", '" + pan1 + "', '" + seq + "', '" + foracid + "', '" + acctType + "', " + '\001' + ", getdate(), 'UpdateLoad', '" + acctType + "', null)";
                        System.out.println("About to insert into pcCardAccounts for " + pan3);
                        System.out.println("insert2    " + insert2);
                        success = (stmt.executeUpdate(insert2) > 0);
                        System.out.println("Finished inserting into pcCardAccounts for " + pan3 + ", success = " + success);
                    }
                    if (success) {
                        String sql6 = " select count(*) from pc_accounts_" + postcardalias + "_a where account_id ='" + foracid + "'";
                        System.out.println("sql3    " + sql6);
                        boolean acctExists = false;
                        rs2 = stmt.executeQuery(sql6);
                        System.out.println("sql3    " + sql6);
                        rs2.next();
                        if (rs2.getInt(1) > 0) {
                            acctExists = true;
                            System.out.println("acctExists    " + acctExists);
                        }
                        System.out.println("acctExists value   " + acctExists);
                        if (!acctExists) {
                            System.out.println("About to insert into pc_accounts for " + pan3);
                            String insert3 = "insert into pc_accounts_" + postcardalias + "_a values(" + postcardalias + ", '" + foracid + "', '" + acctType + "', '566', getdate(), 'UpdateLoad', null, null, null, null, null, null)";
                            System.out.println("insert1    " + insert3);
                            success = (stmt.executeUpdate(insert3) > 0);
                            System.out.println("Finished inserting into pc_accounts for " + pan3 + ", success = " + success);
                        }
                    }
                    if (stmt != null) stmt.close();
                    if (success) {
                        String updateSQL3 = "UPDATE pc_cards_" + postcardalias + "_a SET default_account_type = ? WHERE PAN = ?  and seq_nr = ? ";
                        pstmt = postCardConn.prepareStatement(updateSQL3);
                        pstmt.setString(1, acctType);
                        pstmt.setString(2, pan1);
                        pstmt.setString(3, seq);
                        System.out.println("About to update pc_cards for " + pan3);
                        System.out.println("updateSQL31111    " + updateSQL3);
                        System.out.println("acctType    " + acctType);
                        System.out.println("pan1    " + pan1);
                        System.out.println("seq    " + seq);
                        success = (pstmt.executeUpdate() > 0);
                        System.out.println("Finished updating pc_cards for " + pan3 + ", success = " + success);
                        if (pstmt != null) {
                            pstmt.close();
                            pstmt = null;
                        }
                    }
                    boolean custExist = false;
                    String sql7 = " select count(*) from pc_customers_" + postcardalias + "_a where customer_id ='" + internalCustID + "'";
                    System.out.println("sql6    " + sql7);
                    stmt3 = postCardConn.createStatement();
                    rs2 = stmt3.executeQuery(sql7);
                    rs2.next();
                    if (rs2.getInt(1) > 0) custExist = true;
                    if (stmt3 != null) {
                        stmt3.close();
                        stmt3 = null;
                    }
                    if (custExist) {
                        String updateSQL4 = "UPDATE pc_customers_" + postcardalias + "_a SET c1_first_name = ?, c1_last_name = ?,c1_name_on_card= ? WHERE customer_id = ? ";
                        pstmt = postCardConn.prepareStatement(updateSQL4);
                        pstmt.setString(1, firstName);
                        pstmt.setString(2, lastName);
                        pstmt.setString(3, nameOnCard);
                        pstmt.setString(4, internalCustID);
                        System.out.println("About to update pcCustomer for " + pan3);
                        System.out.println("updateSQL3    " + updateSQL4);
                        System.out.println("firstName    " + firstName);
                        System.out.println("lastName    " + lastName);
                        System.out.println("nameOnCard    " + nameOnCard);
                        System.out.println("internalCustID    " + internalCustID);
                        success = (pstmt.executeUpdate() > 0);
                        System.out.println("Finished updating pcCustomer for " + pan3 + ", success = " + success);
                        if (pstmt != null) {
                            pstmt.close();
                            pstmt = null;
                        }
                    }
                    if (stmt != null) stmt.close();
                    if (success) {
                        String updateSQL5 = "UPDATE " + tablenamereq + " SET STATUS = 'A' , ACTIVATION_DATE = SYSDATE WHERE PAN = '" + pan2 + "'";
                        System.out.println("updateSQL " + updateSQL5);
                        pstmt = localConn.prepareStatement(updateSQL5);
                        System.out.println("About to update local database for " + pan3);
                        success = (pstmt.executeUpdate() > 0);
                        System.out.println("Finished updating local database for " + pan3 + ", success = " + success);
                    }
                    if (pstmt != null) {
                        pstmt.close();
                        pstmt = null;
                    }
                    if (success) {
                        postCardConn.commit();
                        postCardConn.setAutoCommit(true);
                        System.out.println("Pan   " + pan3 + " and  account  " + foracid + "  sucessfully Updated on Postcard");
                    } else {
                        System.out.println("Pan   " + pan3 + " and  account  " + foracid + "  is not sucessfully Updated on Postcard");
                        postCardConn.rollback();
                        postCardConn.setAutoCommit(false);
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                System.out.println("====================================================\n");
            }
        } catch (SQLException ex2) {
            ex2.printStackTrace();
            try {
                if (rs != null) {
                    rs.close();
                    rs = null;
                }
                if (pstmt != null) {
                    pstmt.close();
                    pstmt = null;
                }
                if (localConn != null) {
                    localConn.close();
                    localConn = null;
                }
                if (postCardConn != null) {
                    postCardConn.close();
                    postCardConn = null;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                    rs = null;
                }
                if (pstmt != null) {
                    pstmt.close();
                    pstmt = null;
                }
                if (localConn != null) {
                    localConn.close();
                    localConn = null;
                }
                if (postCardConn != null) {
                    postCardConn.close();
                    postCardConn = null;
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    public static String PanDecryption(Connection conn, String pan, String key) {
        String vpan = null;
        try {
            System.out.println("I am here 33333333333333333");
            CallableStatement cstmt = conn.prepareCall("{? = call PCIDSS_CARDS_MOD_PKG.PCIDSS_Cards_decrypt(?,?)}");
            cstmt.registerOutParameter(1, 12);
            cstmt.setString(2, pan);
            cstmt.setString(3, key);
            cstmt.executeUpdate();
            vpan = cstmt.getString(1);
            System.out.println("Decriptpan  " + vpan.trim());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return vpan.trim();
    }

    public static void main(String[] args) {
        try {
            init();
        } catch (Exception ex) {
            Logger.getLogger(ServiceUtilOld.class.getName()).log(Level.SEVERE, (String) null, ex);
        }
    }
}
