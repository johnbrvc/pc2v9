// Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.clics.API202601;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.csus.ecs.pc2.core.IInternalController;
import edu.csus.ecs.pc2.core.StringUtilities;
import edu.csus.ecs.pc2.core.Utilities;
import edu.csus.ecs.pc2.core.log.Log;
import edu.csus.ecs.pc2.core.model.IInternalContest;
import edu.csus.ecs.pc2.services.core.JSONUtilities;

/**
 * Contains logo information about the system providing the API feed (PC2, in this case).
 *
 * @author John Buck
 *
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class CLICSProviderLogo {

    @JsonProperty
    private String href;

    @JsonProperty
    private String filename;

    @JsonProperty
    private String hash;

    @JsonProperty
    private String mime;

    @JsonProperty
    private Integer width;

    @JsonProperty
    private Integer height;

    @JsonProperty
    private String [] tags;

    private Log log;

    boolean validFile = false;

    public static final String IMAGES_ENDPOINT = "images/logos";

    class LogoImageInfo {
        private int width;
        private int height;
        private String md5Hash;

        public LogoImageInfo(int width, int height, String md5Hash) {
            this.width = width;
            this.height = height;
            this.md5Hash = md5Hash;
        }
        int getWidth() {
            return width;
        }
        int getHeight() {
            return height;
        }
        String getMD5Hash() {
            return md5Hash;
        }
    };

    /**
     * Fill in API Provider information properties (for the version endpoint)
     *
     * @param versionInfo
     */
    public CLICSProviderLogo(IInternalContest model, IInternalController controller, Path logoPath, String [] logoTags) {
        this.log = controller.getLog();
        LogoImageInfo info = getLogoInfo(logoPath);
        // We require a valid LogoImageInfo object
        if(info != null) {
            if(info.getWidth() > 0 && info.getHeight() > 0) {
                width = Integer.valueOf(info.getWidth());
                height = Integer.valueOf(info.getHeight());
            }
            hash = info.getMD5Hash();
            validFile = true;
        }
        if(logoTags != null && logoTags.length > 0) {
            tags = Arrays.copyOf(logoTags, logoTags.length);
        }

        filename = logoPath.getFileName().toString();
        // eg.  /images/logos/logo.png
        href = "/" + IMAGES_ENDPOINT + "/" + filename;
        int extIndex = filename.lastIndexOf('.');
        if(extIndex > 0) {
            String ext = filename.substring(extIndex+1);
            // mime requires "x-ico" for an icon, legacy stuff
            if(ext.equalsIgnoreCase("ico")) {
                ext = "x-ico";
            }
            mime = "image/" + ext;
        } else {
            // Reasonable default
            mime = "image/png";
            validFile = false;
        }
    }

    public String toJSON() {

        try {
            ObjectMapper mapper = JSONUtilities.getObjectMapper();
            return mapper.writeValueAsString(this);
        } catch (Exception e) {
            return "Error creating JSON for version info " + e.getMessage();
        }
    }

    /**
     * Get information about the supplied image file
     *
     * @param imageFileName
     * @return Filled in LogoImageInfo on success, null on failure
     */
    private LogoImageInfo getLogoInfo(Path imageFile) {
        try (ImageInputStream in = ImageIO.createImageInputStream(imageFile.toFile())) {
            int width = 0;
            int height = 0;
            String md5Hash = Utilities.getMD5Checksum(imageFile);
            if(StringUtilities.isEmpty(md5Hash)) {
                return null;
            }

            final Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(in);
                    width = reader.getWidth(0);
                    height = reader.getHeight(0);
                } finally {
                    reader.dispose();
                }
            }
            return(new LogoImageInfo(width, height, md5Hash));
        } catch (Exception e) {
            if(log != null) {
                log.log(Log.WARNING, "Could not obtain information about logo file " + imageFile.getFileName() + " in " + imageFile.getParent(), e);
            }
        }
        return null;
    }

    /**
     * Return true if this logo object contains valid information, false otherwise.
     *
     * @return true if valid, false if not valid
     */
    boolean isValid() {
        return validFile;
    }
}
