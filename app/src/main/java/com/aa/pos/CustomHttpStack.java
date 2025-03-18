package com.aa.pos;


import com.android.volley.toolbox.HurlStack;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

// Create a custom HttpStack class that uses NukeSSLCerts
public class CustomHttpStack extends HurlStack {
    @Override
    protected HttpURLConnection createConnection(URL url) throws IOException {
        // Use NukeSSLCerts to create SSLSocketFactory and HostnameVerifier
        NukeSSLCerts nukeSSLCerts = new NukeSSLCerts();
        nukeSSLCerts.nuke();
        HttpsURLConnection httpsURLConnection = (HttpsURLConnection) super.createConnection(url);
        httpsURLConnection.setSSLSocketFactory(nukeSSLCerts.getSSLSocketFactory());
        httpsURLConnection.setHostnameVerifier(nukeSSLCerts.getHostnameVerifier());
        return httpsURLConnection;
    }
}

