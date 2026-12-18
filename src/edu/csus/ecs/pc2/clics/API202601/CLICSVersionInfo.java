// Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.clics.API202601;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.csus.ecs.pc2.VersionInfo;
import edu.csus.ecs.pc2.core.IInternalController;
import edu.csus.ecs.pc2.core.model.IInternalContest;
import edu.csus.ecs.pc2.services.core.JSONUtilities;

/**
 * CLICS API Version Info.
 *
 * @author Douglas A. Lane <pc2@ecs.csus.edu>
 * @author John Buck
 *
 */
public class CLICSVersionInfo {

    @JsonProperty
    private String version;

    @JsonProperty
    private String version_url;

    @JsonProperty
    private CLICSProvider provider;

    /**
     * Fill in the API version information properties
     *
     * @param versionInfo
     */
    public CLICSVersionInfo(IInternalContest model, IInternalController controller, VersionInfo versionInfo) {
        provider = new CLICSProvider(model, controller, versionInfo);
        version = ResourceConfig202601.CLICS_API_VERSION;
        version_url = ResourceConfig202601.CLICS_API_VERSION_URL;
    }

    public String toJSON() {

        try {
            ObjectMapper mapper = JSONUtilities.getObjectMapper();
            return mapper.writeValueAsString(this);
        } catch (Exception e) {
            return "Error creating JSON for CLICS version info " + e.getMessage();
        }
    }
}
