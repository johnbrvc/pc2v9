// Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.clics.API202601;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.csus.ecs.pc2.VersionInfo;
import edu.csus.ecs.pc2.core.Constants;
import edu.csus.ecs.pc2.core.FileUtilities;
import edu.csus.ecs.pc2.core.IInternalController;
import edu.csus.ecs.pc2.core.model.IInternalContest;
import edu.csus.ecs.pc2.services.core.JSONUtilities;

/**
 * Contains information about the system providing the API feed (PC2, in this case).
 *
 * @author John Buck
 *
 */

public class CLICSProvider {

    @JsonProperty
    private String name;

    @JsonProperty
    private String version;

    @JsonProperty
    private CLICSProviderLogo [] logos;

    private static final String [] LOGO_TAGS = { "dark", "light" };

    /**
     * Fill in API Provider information properties (for the version endpoint)
     *
     * @param versionInfo
     */
    public CLICSProvider(IInternalContest model, IInternalController controller, VersionInfo versionInfo) {
        name = "PC2";
        version = versionInfo.getPC2Version() + " build " + versionInfo.getBuildNumber();

        List<Path> logoFiles = FileUtilities.getMultiSpecDirectoryEntries(Constants.LOGO_DIRECTORY_NAME, Constants.LOGO_FILE_SPECS);

        ArrayList<CLICSProviderLogo> logoList = new ArrayList<CLICSProviderLogo>();
        CLICSProviderLogo nextLogo;
        for(Path logoPath : logoFiles) {
            nextLogo = new CLICSProviderLogo(controller.getLog(), logoPath, LOGO_TAGS);
            if(nextLogo.isValid()) {
                logoList.add(nextLogo);
            }
        }
        if(!logoList.isEmpty()) {
            logos = logoList.toArray(new CLICSProviderLogo [0]);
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
}
