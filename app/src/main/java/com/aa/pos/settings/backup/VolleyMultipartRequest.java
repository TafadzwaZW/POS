package com.aa.pos.settings.backup;

import android.os.Build;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Map;

public class VolleyMultipartRequest extends Request<NetworkResponse> {

    private final Response.Listener<NetworkResponse> mListener;
    private final Response.ErrorListener mErrorListener;
    private final Map<String, String> mParams;
    private final File file;

    private final String boundary = "boundary-" + System.currentTimeMillis();
    private final String mimeType = "multipart/form-data; boundary=" + boundary;

    public VolleyMultipartRequest(int method, String url,
                                  Map<String, String> params,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener,
                                  File file) {
        super(method, url, errorListener);
        this.mListener = listener;
        this.mErrorListener = errorListener;
        this.mParams = params;
        this.file = file;
    }

    @Override
    public String getBodyContentType() {
        return mimeType;
    }

    @Override
    public byte[] getBody() {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();

        try {
            // Text params
            for (String key : mParams.keySet()) {
                bos.write(("--" + boundary + "\r\n").getBytes());
                bos.write(("Content-Disposition: form-data; name=\"" + key + "\"\r\n\r\n").getBytes());
                bos.write((mParams.get(key) + "\r\n").getBytes());
            }

            // File param
            bos.write(("--" + boundary + "\r\n").getBytes());
            bos.write(("Content-Disposition: form-data; name=\"backup_file\"; filename=\"" + file.getName() + "\"\r\n").getBytes());
            bos.write(("Content-Type: application/octet-stream\r\n\r\n").getBytes());

            byte[] fileBytes = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                fileBytes = Files.readAllBytes(file.toPath());
            }
            bos.write(fileBytes);
            bos.write("\r\n".getBytes());

            bos.write(("--" + boundary + "--\r\n").getBytes());

        } catch (Exception e) {
            e.printStackTrace();
        }

        return bos.toByteArray();
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }
}
