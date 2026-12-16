// Copyright (C) 1989-2026 PC2 Development Team: John Clevenger, Douglas Lane, Samir Ashoo, and Troy Boudreau.
package edu.csus.ecs.pc2.core.standings.json;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.Id;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * JSON
 *
 * @author Douglas A. Lane <pc2@ecs.csus.edu>
 *
 */

//The following annotation tells the Jackson ObjectMapper not to include "type information" when it serializes
//objects of this class (the default is to include the fully-qualified class name as an additional JSON element).
//(Note that exclusion of such type information means that generated JSON cannot subsequently be accurately DESERIALIZED...)
@JsonTypeInfo(use=Id.NONE)
public class StandingScore {

    //     "score":
    // {"num_solved":12,
    // "total_time":145
    // }
    // total_time may also be a RELTIME, eg:
    // "total_time": "02:25:03.123"
    //      which would be converted to 145

    @JsonDeserialize(using=ReltimeToLongDeserializer.class)
    private long total_time;

    @JsonProperty
    private int num_solved;

//    Optional and we don't implement it.
//    @JsonDeserialize(using=ReltimeToLongDeserializer.class)
//    private long time;


    public long getTotal_time() {
        return total_time;
    }

    public void setTotal_time(long total_time) {
        this.total_time = total_time;
    }

    public int getNum_solved() {
        return num_solved;
    }

    public void setNum_solved(int num_solved) {
        this.num_solved = num_solved;
    }

//    public long get_time() {
//        return time;
//    }
}
