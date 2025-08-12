// package com.ecobank.cardlinkingprimeapi.postilion;

// import java.io.IOException;
// import java.io.InputStream;
// import java.text.SimpleDateFormat;
// import java.util.Date;

// import org.apache.commons.configuration.PropertiesConfiguration;
// import org.jpos.iso.FilteredChannel;
// import org.jpos.iso.ISOChannel;
// import org.jpos.iso.ISOComponent;
// import org.jpos.iso.ISOException;
// import org.jpos.iso.ISOMsg;
// import org.jpos.iso.ISOPackager;
// import org.jpos.iso.channel.PostChannel;
// import org.jpos.iso.packager.GenericPackager;
// import org.jpos.util.LogListener;
// import org.jpos.util.LogSource;
// import org.jpos.util.Logger;
// import org.jpos.util.SimpleLogListener;

// public class ServerUtil {
//     private static PropertiesConfiguration conf;
//     private static ISOPackager customPackager;
//     private static ISOChannel channel;
//     private static SimpleDateFormat df = new SimpleDateFormat("MMddHHmmss");
//     private static SimpleDateFormat cf = new SimpleDateFormat("YYYYMMdd");
//      private static boolean initialized = false;

//     public static synchronized void init() throws Exception {
//         customPackager = (ISOPackager) new GenericPackager(ServerUtil.class.getResourceAsStream("postpack95.xml")) {
//             public byte[] pack(ISOComponent var1) throws ISOException {
//                 byte[] binaryImage = super.pack(var1);
//                 System.out.println(new String(binaryImage));
//                 return binaryImage;
//             }
//         };

//         // customPackager = new NonValidatingGenericPackager(ServerUtil.class.getResourceAsStream("/postpack95.xml"));

//         conf = new PropertiesConfiguration("server.properties");
//         String address = conf.getString("SERVER_IP");
//         int port = conf.getInt("SERVER_PORT");
//         Logger logger = new Logger();
//         logger.addListener((LogListener) new SimpleLogListener(System.out));
//         channel = (ISOChannel) new PostChannel(address, port, customPackager) {
//             protected void sendMessage(byte[] b, int offset, int len) throws IOException {
//                 for (int i = 0; i < len; i++) this.serverOut.write((char) (b[offset + i] & 0xFF));
//             }
//         };
//         ((LogSource) channel).setLogger(logger, "Instant Card Update");
//         ((FilteredChannel) channel).addIncomingFilter(new NetworkMessageFilter());
//     }

// //      public static synchronized void init() throws Exception {
// //     if (initialized && conf != null) {
// //         return;
// //     }

// //     try {
// //         System.out.println("Initializing ServerUtil...");

// //         System.setProperty("javax.xml.parsers.DocumentBuilderFactory",
// //             "com.sun.org.apache.xerces.internal.jaxp.DocumentBuilderFactoryImpl");
// //         System.setProperty("javax.xml.validation.SchemaFactory:http://www.w3.org/2001/XMLSchema",
// //             "com.sun.org.apache.xerces.internal.jaxp.validation.XMLSchemaFactory");

// //         // Disable DTD loading
// //         System.setProperty("org.xml.sax.driver", "org.apache.xerces.parsers.SAXParser");

// //         InputStream packagerStream = null;

// //         System.out.println(packagerStream);

// //         // Check if postpack95.xml exists
// //         packagerStream = ServerUtil.class.getResourceAsStream("/postpack95.xml");
// //         // InputStream packagerStream = ServerUtil.class.getClassLoader().getResourceAsStream("postpack95.xml");
// //         if (packagerStream == null) {
// //             throw new Exception("postpack95.xml not found in classpath. Make sure it's in the same package as ServerUtil.java");
// //         }

// //         // Try to create packager with better error handling
// //         try {
// //             customPackager = new GenericPackager(packagerStream) {
// //                 public byte[] pack(ISOComponent var1) throws ISOException {
// //                     byte[] binaryImage = super.pack(var1);
// //                     System.out.println(new String(binaryImage));
// //                     return binaryImage;
// //                 }
// //             };
// //             System.out.println("Custom packager initialized successfully");
// //         } catch (ISOException e) {
// //             if (e.getMessage().contains("generic-packager-1.0.dtd")) {
// //                 throw new Exception("DTD file missing. Either:\n" +
// //                     "1. Add generic-packager-1.0.dtd to your project root, or\n" +
// //                     "2. Remove/comment the DOCTYPE declaration from postpack95.xml\n" +
// //                     "Original error: " + e.getMessage());
// //             }
// //             throw e;
// //         }

// //         conf = new PropertiesConfiguration("server.properties");
// //         if (conf == null) {
// //             throw new Exception("Failed to load server.properties");
// //         }

// //         String address = conf.getString("SERVER_IP");
// //         int port = conf.getInt("SERVER_PORT");

// //         if (address == null || address.trim().isEmpty()) {
// //             throw new Exception("SERVER_IP not configured in server.properties");
// //         }
// //         System.out.println("Configuration loaded - Server: " + address + ":" + port);

// //         Logger logger = new Logger();
// //         logger.addListener((LogListener) new SimpleLogListener(System.out));
// //         channel = (ISOChannel) new PostChannel(address, port, customPackager) {
// //             protected void sendMessage(byte[] b, int offset, int len) throws IOException {
// //                 for (int i = 0; i < len; i++) this.serverOut.write((char) (b[offset + i] & 0xFF));
// //             }
// //         };
// //         ((LogSource) channel).setLogger(logger, "Instant Card Update");
// //         ((FilteredChannel) channel).addIncomingFilter(new NetworkMessageFilter());

// //         initialized = true;
// //         System.out.println("ServerUtil initialized successfully");

// //     } catch (Exception e) {
// //         System.err.println("Failed to initialize ServerUtil: " + e.getMessage());
// //         e.printStackTrace();
// //         conf = null;
// //         customPackager = null;
// //         channel = null;
// //         initialized = false;
// //         throw e;
// //     }
// // }

//     public static boolean sendRequest(String pan, String expiryDate, String cardRequest, String requestId) throws Exception {
//         PomReader.readFile();
//         // Ensure initialization before proceeding
//         if (!initialized || conf == null) {
//             System.out.println("ServerUtil not initialized, calling init()...");
//             init();
//         }
//         ISOMsg r;
//         StringBuffer request = new StringBuffer("216Postilion:UserID19postilion220Postilion:UserDomain21210.8.186.100234Postilion:CardManagementUpdateLoad");
//         int length = cardRequest.length();
//         int lenSize = String.valueOf(length).length();
//         request.append(lenSize).append(length).append(cardRequest);
//         String currDate = df.format(new Date());
//         int sequenceNo = 0;
//         synchronized (conf) {
//             String currentDate = cf.format(new Date());
//             if (conf.getString("CURRENT_DATE") == null || !currentDate.equals(conf.getString("CURRENT_DATE"))) {
//                 System.out.println("New Date...");
//                 conf.setProperty("CURRENT_DATE", currentDate);
//                 sequenceNo = 1;
//             } else {
//                 System.out.println("Same Date..." + currentDate + " : " + conf.getInt("SEQUENCE_NO"));
//                 sequenceNo = conf.getInt("SEQUENCE_NO");
//             }
//             System.out.println("Sequence No:  " + sequenceNo);
//             conf.setProperty("SEQUENCE_NO", Integer.valueOf(sequenceNo + 1));
//             conf.save();
//         }
//         String stan = "000000".substring(String.valueOf(sequenceNo).length()) + sequenceNo;
//         ISOMsg m = new ISOMsg();
//         m.setPackager(customPackager);
//         m.setMTI("0320");
//         m.set(2, pan);
//         m.set(7, currDate);
//         m.set(11, stan);
//         m.set(12, currDate.substring(4));
//         m.set(13, currDate.substring(0, 4));
//         m.set(14, expiryDate);
//         m.set(41, "12345678");
//         m.set(42, "123456789012345");
//         m.set(91, "2");
//         m.set(101, "CARD_MANAGEMENT");
//         ISOMsg sub = new ISOMsg(127);
//         sub.set(2, currDate.substring(4) + ":" + stan + ":" + requestId);
//         sub.set(22, request.toString());
//         m.set((ISOComponent) sub);
//         System.out.println("Sending Request to Postilion...");
//         channel.connect();
//         channel.send(m);
//     //     do {
//     //         r = channel.receive();
//     //         System.out.println(r.getMTI());
//     //     } while (!"0330".equals(r.getMTI()));
//     //     channel.disconnect();
//     //     System.out.println("Postilion Response: " + r.getString(39));
//     //     return r.getString(39).equals("00");
//     // }
//     try {
//             channel.connect();
//             channel.send(m);
//             do {
//                 r = channel.receive();
//                 System.out.println(r.getMTI());
//             } while (!"0330".equals(r.getMTI()));
//         } finally {
//             channel.disconnect();
//         }

//         System.out.println("Postilion Response: " + r.getString(39));
//         return r.getString(39).equals("00");
//     }

//      public static boolean isInitialized() {
//         return initialized && conf != null;
//     }
// }

package com.ecobank.cardlinkingprimeapi.postilion;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.locks.ReentrantLock;

import org.apache.commons.configuration.PropertiesConfiguration;
import org.jpos.iso.FilteredChannel;
import org.jpos.iso.ISOChannel;
import org.jpos.iso.ISOComponent;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.channel.PostChannel;
import org.jpos.iso.packager.GenericPackager;
import org.jpos.util.LogListener;
import org.jpos.util.LogSource;
import org.jpos.util.Logger;
import org.jpos.util.SimpleLogListener;

/**
 * Utility class for handling ISO 8583 communication with Postilion system
 * for card management operations.
 */
public class ServerUtil {
    private static final Object INIT_LOCK = new Object();
    private static final ReentrantLock SEQUENCE_LOCK = new ReentrantLock();

    private static volatile PropertiesConfiguration conf;
    private static volatile ISOPackager customPackager;
    private static volatile ISOChannel channel;
    private static volatile boolean initialized = false;

    // Thread-safe date formatters
    private static final ThreadLocal<SimpleDateFormat> DATE_FORMATTER = ThreadLocal
            .withInitial(() -> new SimpleDateFormat("MMddHHmmss"));
    private static final ThreadLocal<SimpleDateFormat> CURRENT_DATE_FORMATTER = ThreadLocal
            .withInitial(() -> new SimpleDateFormat("YYYYMMdd"));

    // Configuration constants
    private static final String PACKAGER_FILE = "postpack95.xml";
    private static final String PROPERTIES_FILE = "server.properties";
    // src/main/java/com/ecobank/cardlinkingprimeapi/config/server.properties
    private static final String MTI_REQUEST = "0320";
    private static final String MTI_RESPONSE = "0330";
    private static final String SUCCESS_RESPONSE = "00";

    /**
     * Initializes the ServerUtil with packager and channel configuration.
     * This method is thread-safe and idempotent.
     * 
     * @throws Exception if initialization fails
     */
    public static void init() throws Exception {
        if (initialized && conf != null && customPackager != null && channel != null) {
            return; // Already initialized
        }

        // Load properties from external file path
        String propertiesPath = PROPERTIES_FILE;
        File propertiesFile = new File(propertiesPath);

        if (!propertiesFile.exists()) {
            throw new Exception("Properties file not found at: " + propertiesFile.getAbsolutePath());
        }

        synchronized (INIT_LOCK) {
            if (initialized && conf != null && customPackager != null && channel != null) {
                return; // Double-check after acquiring lock
            }

            try {
                System.out.println("Initializing ServerUtil...");

                // Initialize packager
                customPackager = createPackager();
                System.out.println("Custom packager initialized successfully");

                // Load configuration
                conf = loadConfiguration();
                System.out.println("Configuration loaded successfully");

                // Initialize channel
                channel = createChannel();
                System.out.println("Channel initialized successfully");

                initialized = true;
                System.out.println("ServerUtil initialized successfully");

            } catch (Exception e) {
                System.err.println("Failed to initialize ServerUtil: " + e.getMessage());
                e.printStackTrace();

                // Cleanup on failure
                cleanup();
                throw new Exception("ServerUtil initialization failed", e);
            }
        }
    }

    /**
     * Creates and configures the ISO packager.
     */
    private static ISOPackager createPackager() throws Exception {
        InputStream packagerStream = ServerUtil.class.getResourceAsStream("/" +
                PACKAGER_FILE);
        if (packagerStream == null) {
            packagerStream = ServerUtil.class.getResourceAsStream(PACKAGER_FILE);
        }

        if (packagerStream == null) {
            throw new Exception(PACKAGER_FILE + " not found in classpath. " +
                    "Make sure it's in the resources folder or same package as ServerUtil.java");
        }

        try {
            return new GenericPackager(packagerStream) {
                @Override
                public byte[] pack(ISOComponent component) throws ISOException {
                    byte[] binaryImage = super.pack(component);
                    if (System.getProperty("debug.iso.messages", "false").equals("true")) {
                        System.out.println("Packed ISO message: " + new String(binaryImage));
                    }
                    return binaryImage;
                }
            };
        } catch (ISOException e) {
            if (e.getMessage() != null &&
                    e.getMessage().contains("generic-packager-1.0.dtd")) {
                throw new Exception("DTD validation error. Consider:\n" +
                        "1. Adding generic-packager-1.0.dtd to your classpath, or\n" +
                        "2. Removing the DOCTYPE declaration from " + PACKAGER_FILE + "\n" +
                        "Original error: " + e.getMessage(), e);
            }
            throw new Exception("Failed to create ISO packager", e);
        }
    }

    // try {
    // System.out.println("Initializing ServerUtil...");

    // // Check if postpack95.xml exists
    // InputStream packagerStream =
    // ServerUtil.class.getResourceAsStream("postpack95.xml");
    // if (packagerStream == null) {
    // throw new Exception(
    // "postpack95.xml not found in classpath. Make sure it's in the same package as
    // ServerUtil.java");
    // }

    // // Try to create packager with better error handling
    // try {
    // customPackager = new GenericPackager(packagerStream) {
    // public byte[] pack(ISOComponent var1) throws ISOException {
    // byte[] binaryImage = super.pack(var1);
    // System.out.println(new String(binaryImage));
    // return binaryImage;
    // }
    // };
    // System.out.println("Custom packager initialized successfully");
    // } catch (ISOException e) {
    // if (e.getMessage().contains("generic-packager-1.0.dtd")) {
    // throw new Exception("DTD file missing. Either:\n" +
    // "1. Add generic-packager-1.0.dtd to your project root, or\n" +
    // "2. Remove/comment the DOCTYPE declaration from postpack95.xml\n" +
    // "Original error: " + e.getMessage());
    // }
    // throw e;
    // }

    // // Load properties from external file path
    // String propertiesPath =
    // "src/main/java/com/ecobank/cardlinkingprimeapi/config/server.properties";
    // File propertiesFile = new File(propertiesPath);

    // if (!propertiesFile.exists()) {
    // throw new Exception("Properties file not found at: " +
    // propertiesFile.getAbsolutePath());
    // }

    // try {
    // conf = new PropertiesConfiguration(propertiesFile);
    // System.out.println("Properties loaded from: " +
    // propertiesFile.getAbsolutePath());
    // } catch (Exception e) {
    // throw new Exception("Failed to load configuration from " + propertiesPath +
    // ": " + e.getMessage());
    // }

    // if (conf == null) {
    // throw new Exception("Failed to load server.properties");
    // }

    // String address = conf.getString("SERVER_IP");
    // int port = conf.getInt("SERVER_PORT");

    // if (address == null || address.trim().isEmpty()) {
    // throw new Exception("SERVER_IP not configured in server.properties");
    // }
    // System.out.println("Configuration loaded - Server: " + address + ":" + port);

    // Logger logger = new Logger();
    // logger.addListener((LogListener) new SimpleLogListener(System.out));
    // channel = (ISOChannel) new PostChannel(address, port, customPackager) {
    // protected void sendMessage(byte[] b, int offset, int len) throws IOException
    // {
    // for (int i = 0; i < len; i++)
    // this.serverOut.write((char) (b[offset + i] & 0xFF));
    // }
    // };
    // ((LogSource) channel).setLogger(logger, "Instant Card Update");
    // ((FilteredChannel) channel).addIncomingFilter(new NetworkMessageFilter());

    // initialized = true;
    // System.out.println("ServerUtil initialized successfully");

    // } catch (Exception e) {
    // System.err.println("Failed to initialize ServerUtil: " + e.getMessage());
    // e.printStackTrace();
    // conf = null;
    // customPackager = null;
    // channel = null;
    // initialized = false;
    // throw e;
    // }
    // }
    // }

    /**
     * Loads the server configuration from properties file.
     */
    private static PropertiesConfiguration loadConfiguration() throws Exception {
        try {
            String propertiesPath = PROPERTIES_FILE;
            File propertiesFile = new File(propertiesPath);

            if (!propertiesFile.exists()) {
                throw new Exception("Properties file not found at: " + propertiesFile.getAbsolutePath());
            }
            
            PropertiesConfiguration config = new PropertiesConfiguration(propertiesFile);
            System.out.println("Properties loaded from: " + propertiesFile.getAbsolutePath());

            // Validate required properties
            String serverIp = config.getString("SERVER_IP");
            if (serverIp == null || serverIp.trim().isEmpty()) {
                throw new Exception("SERVER_IP not configured in " + PROPERTIES_FILE);
            }

            int serverPort = config.getInt("SERVER_PORT", 0);
            if (serverPort <= 0) {
                throw new Exception("SERVER_PORT not properly configured in " + PROPERTIES_FILE);
            }

            System.out.println("Configuration loaded - Server: " + serverIp + ":" + serverPort);
            return config;

        } catch (Exception e) {
            throw new Exception("Failed to load configuration from " + PROPERTIES_FILE, e);
        }
    }

    /**
     * Creates and configures the ISO channel.
     */
    private static ISOChannel createChannel() throws Exception {
        String address = conf.getString("SERVER_IP");
        int port = conf.getInt("SERVER_PORT");

        Logger logger = new Logger();
        logger.addListener(new SimpleLogListener(System.out));

        ISOChannel isoChannel = new PostChannel(address, port, customPackager) {
            @Override
            protected void sendMessage(byte[] b, int offset, int len) throws IOException {
                for (int i = 0; i < len; i++) {
                    this.serverOut.write((char) (b[offset + i] & 0xFF));
                }
            }
        };

        ((LogSource) isoChannel).setLogger(logger, "Card Management Channel");
        ((FilteredChannel) isoChannel).addIncomingFilter(new NetworkMessageFilter());

        return isoChannel;
    }

    /**
     * Sends a card management request to the Postilion system.
     * 
     * @param pan         Primary Account Number
     * @param expiryDate  Card expiry date
     * @param cardRequest Card management request XML
     * @param requestId   Unique request identifier
     * @return true if request was successful (response code "00"), false otherwise
     * @throws Exception if communication fails
     */
    public static boolean sendRequest(String pan, String expiryDate, String cardRequest, String requestId)
            throws Exception {

        // Validate inputs
        validateInputs(pan, expiryDate, cardRequest, requestId);

        // Ensure initialization
        if (!isInitialized()) {
            System.out.println("ServerUtil not initialized, calling init()...");
            init();
        }

        ISOMsg response = null;

        try {
            // Build the request message
            ISOMsg request = buildRequestMessage(pan, expiryDate, cardRequest, requestId);

            System.out.println("Sending request to Postilion...");

            // Send request and receive response
            channel.connect();
            channel.send(request);

            // Wait for the correct response
            do {
                response = channel.receive();
                System.out.println("Received MTI: " + response.getMTI());
            } while (!MTI_RESPONSE.equals(response.getMTI()));

            // Check response
            String responseCode = response.getString(39);
            System.out.println("Postilion Response Code: " + responseCode);

            return SUCCESS_RESPONSE.equals(responseCode);

        } finally {
            // Always disconnect
            try {
                if (channel != null && channel.isConnected()) {
                    channel.disconnect();
                }
            } catch (Exception e) {
                System.err.println("Error disconnecting channel: " + e.getMessage());
            }
        }
    }

    /**
     * Validates input parameters for the request.
     */
    private static void validateInputs(String pan, String expiryDate, String cardRequest, String requestId)
            throws IllegalArgumentException {
        if (pan == null || pan.trim().isEmpty()) {
            throw new IllegalArgumentException("PAN cannot be null or empty");
        }
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Expiry date cannot be null or empty");
        }
        if (cardRequest == null || cardRequest.trim().isEmpty()) {
            throw new IllegalArgumentException("Card request cannot be null or empty");
        }
        if (requestId == null || requestId.trim().isEmpty()) {
            throw new IllegalArgumentException("Request ID cannot be null or empty");
        }
    }

    /**
     * Builds the ISO 8583 request message.
     */
    private static ISOMsg buildRequestMessage(String pan, String expiryDate, String cardRequest, String requestId)
            throws Exception {

        // Build the request buffer
        StringBuilder requestBuffer = new StringBuilder();
        requestBuffer.append(
                "216Postilion:UserID19postilion220Postilion:UserDomain21210.8.186.100234Postilion:CardManagementUpdateLoad");

        int length = cardRequest.length();
        int lenSize = String.valueOf(length).length();
        requestBuffer.append(lenSize).append(length).append(cardRequest);

        // Get current date and sequence number
        String currDate = DATE_FORMATTER.get().format(new Date());
        int sequenceNo = getNextSequenceNumber();

        // Format STAN (System Trace Audit Number)
        String stan = String.format("%06d", sequenceNo);

        // Build ISO message
        ISOMsg message = new ISOMsg();
        message.setPackager(customPackager);
        message.setMTI(MTI_REQUEST);
        message.set(2, pan);
        message.set(7, currDate);
        message.set(11, stan);
        message.set(12, currDate.substring(4));
        message.set(13, currDate.substring(0, 4));
        message.set(14, expiryDate);
        message.set(41, "12345678");
        message.set(42, "123456789012345");
        message.set(91, "2");
        message.set(101, "CARD_MANAGEMENT");

        // Add sub-message
        ISOMsg subMessage = new ISOMsg(127);
        subMessage.set(2, currDate.substring(4) + ":" + stan + ":" + requestId);
        subMessage.set(22, requestBuffer.toString());
        message.set(subMessage);

        return message;
    }

    /**
     * Gets the next sequence number in a thread-safe manner.
     */
    private static int getNextSequenceNumber() throws Exception {
        SEQUENCE_LOCK.lock();
        try {
            String currentDateStr = CURRENT_DATE_FORMATTER.get().format(new Date());
            String storedDate = conf.getString("CURRENT_DATE");

            int sequenceNo;
            if (storedDate == null || !currentDateStr.equals(storedDate)) {
                System.out.println("New date detected, resetting sequence number");
                conf.setProperty("CURRENT_DATE", currentDateStr);
                sequenceNo = 1;
            } else {
                sequenceNo = conf.getInt("SEQUENCE_NO", 1);
            }

            System.out.println("Current sequence number: " + sequenceNo);
            conf.setProperty("SEQUENCE_NO", sequenceNo + 1);
            conf.save();

            return sequenceNo;

        } finally {
            SEQUENCE_LOCK.unlock();
        }
    }

    /**
     * Checks if ServerUtil is properly initialized.
     */
    public static boolean isInitialized() {
        return initialized && conf != null && customPackager != null && channel != null;
    }

    /**
     * Cleanup method to reset all static resources.
     */
    private static void cleanup() {
        conf = null;
        customPackager = null;
        channel = null;
        initialized = false;
    }

    /**
     * Shutdown method to properly close resources.
     */
    public static void shutdown() {
        synchronized (INIT_LOCK) {
            try {
                if (channel != null && channel.isConnected()) {
                    channel.disconnect();
                }
            } catch (Exception e) {
                System.err.println("Error during shutdown: " + e.getMessage());
            } finally {
                cleanup();
                System.out.println("ServerUtil shutdown completed");
            }
        }
    }
}