package com.rumpus.common.util;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;

public class DateTimeHelpers {

    /**
     *
     * @return Date object if able to parse, else return null
     */
    public static Date dd_MM_yyyy(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        Date dateObject = null;
        try {
            dateObject = sdf.parse(date);
        } catch (ParseException exception) {
            com.rumpus.common.Builder.LogBuilder
                    .logBuilderFromStringArgsNoSpaces(DateTimeHelpers.class, exception.toString());
        }
        return dateObject;
    }

    /**
     * Converts a JDBC Timestamp into an Instant.
     * 
     * @return the Instant or null if timestamp is null
     */
    public static Instant jdbcTimestampToInstant(Timestamp timestamp) {
        return timestamp != null ? timestamp.toInstant() : null;
    }
}
