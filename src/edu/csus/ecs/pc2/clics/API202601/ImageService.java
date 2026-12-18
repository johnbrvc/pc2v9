// Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.clics.API202601;

import java.io.ByteArrayInputStream;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Paths;

import javax.inject.Singleton;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Feature;
import javax.ws.rs.core.FeatureContext;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.ext.Provider;

import edu.csus.ecs.pc2.core.Constants;
import edu.csus.ecs.pc2.core.IInternalController;
import edu.csus.ecs.pc2.core.log.Log;
import edu.csus.ecs.pc2.core.model.IInternalContest;

/**
 * WebService to handle downloading of images from href's supplied by this API
 *
 * @author John Buck
 *
 */
@Path("/images")
@Produces(MediaType.APPLICATION_OCTET_STREAM)
@Provider
@Singleton
public class ImageService implements Feature {

    private IInternalContest model;

    private IInternalController controller;


    public ImageService(IInternalContest inContest, IInternalController inController) {
        super();
        this.model = inContest;
        this.controller = inController;
    }

    /**
     * This method returns a JSON representation of all Runs (Submissions).
     *
     * @return a {@link Response} object containing the Submissions in JSON form
     */
    @GET
    @Produces({"image/png", "image/jpeg", "image/gif", "image/webp", MediaType.APPLICATION_OCTET_STREAM})
    @Path("logos/{logoFileName}")
    public Response getImageLogo(@Context HttpServletRequest servletRequest, @PathParam("logoFileName") String logoFileName, @Context SecurityContext sc) {
        String fileName = Constants.LOGO_DIRECTORY_NAME + "/" + logoFileName;
        byte[] imageBytes = fetchImageBytes(fileName);

        // Just give a 404 on any error
        if(imageBytes == null) {
            return Response.status(Status.NOT_FOUND).build();
        }
        // Detect MIME type from the first few bytes (magic numbers)
        String mimeType = null;
        ByteArrayInputStream is = new ByteArrayInputStream(imageBytes);
        try {
            mimeType = URLConnection.guessContentTypeFromStream(is);
        } catch(Exception e) {
            // ignore, and mimeType will be null
        }

        // If detection of binary data fails, go by the file name
        if (mimeType == null) {
            mimeType = URLConnection.guessContentTypeFromName(fileName);
        }

        if (mimeType == null) {
            // Try ico because the URLConnection class doesn't know about it
            if (fileName.toLowerCase().endsWith(".ico")) {
                mimeType = "image/x-ico";
            } else {
                // Fallback to octet-stream if the type cannot be determined
                mimeType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }

        return Response.ok(imageBytes)
                       .type(mimeType) // Sets the exact Content-Type header
                       .build();
    }

    private byte[] fetchImageBytes(String fileName) {
        byte [] fileBytes = null;

        try {
            java.nio.file.Path imagePath = Paths.get(fileName);
            fileBytes = Files.readAllBytes(imagePath);
        } catch(Exception e) {
            // Don't care, but log it
            controller.getLog().log(Log.WARNING, "ImageService: Can not read supplied image file: " + fileName, e);
        }
        return fileBytes;
    }

    @Override
    public boolean configure(FeatureContext arg0) {
        // TODO Auto-generated method stub
        return false;
    }
}
