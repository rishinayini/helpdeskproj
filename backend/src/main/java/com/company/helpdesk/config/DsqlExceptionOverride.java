package com.company.helpdesk.config;

import java.sql.SQLException;

import com.zaxxer.hikari.SQLExceptionOverride;

/**
 * Tells the connection pool which DSQL errors leave the connection healthy, so it isn't thrown away:
 * 40001 = two saves conflicted, 0A... = DSQL doesn't support that statement.
 */
public class DsqlExceptionOverride implements SQLExceptionOverride {

    @java.lang.Override
    public Override adjudicate(SQLException ex) {
        String state = ex.getSQLState();
        if (state != null && (state.equals("40001") || state.startsWith("0A"))) {
            return Override.DO_NOT_EVICT;
        }
        return Override.CONTINUE_EVICT;
    }
}
