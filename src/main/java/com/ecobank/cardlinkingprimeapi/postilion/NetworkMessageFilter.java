package com.ecobank.cardlinkingprimeapi.postilion;

import org.jpos.iso.ISOChannel;
import org.jpos.iso.ISOFilter;
import org.jpos.iso.ISOMsg;
import org.jpos.util.LogEvent;

public class NetworkMessageFilter implements ISOFilter {
    public ISOMsg filter(ISOChannel channel, ISOMsg m, LogEvent evt) {
        try {
            if ("0800".equals(m.getMTI())) {
                m.setResponseMTI();
                m.set(39, "00");
                channel.send(m);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return m;
    }
}
