//Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.core.standings.json;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import edu.csus.ecs.pc2.core.Utilities;


/**
 * Deserialize a problem's submission time.  If it's an integer number of minutes just use
 * that to be compliant with older CLICS specifications.
 * If it's a RELTIME, convert it to minutes.
 *
 * @author John Buck
 *
 */
public class ReltimeToLongDeserializer extends JsonDeserializer<Long> {

    @Override
    public Long deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        JsonToken token = p.getCurrentToken();

        /*
         * Check for Pre-CLICS_26.01 time as integer number of minutes
         */
        if(token == JsonToken.VALUE_NUMBER_INT) {
            return p.getLongValue();
        }
        /*
         * Must be a reltime
         */
        if(token == JsonToken.VALUE_STRING) {
            long lContestTimeMs = Utilities.convertCLICSContestTimeToMS(p.getText().trim());
            /*
             * lContestTimeMs will be MIN_VALUE if it was a bad time.
             */
            if(lContestTimeMs == Long.MIN_VALUE) {
                throw ctxt.mappingException(Long.class, token);
            }
            return(lContestTimeMs / (60*1000));
        }
        throw ctxt.mappingException(Long.class, token);
    }
}
