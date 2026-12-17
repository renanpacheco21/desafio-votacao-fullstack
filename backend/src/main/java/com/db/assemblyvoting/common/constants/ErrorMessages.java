package com.db.assemblyvoting.common.constants;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static final String VOTING_AGENDA_NOT_FOUND = "Voting agenda not found";
    public static final String VOTING_AGENDA_HAS_SESSIONS = "Voting agenda cannot be modified because it has associated voting sessions";
    public static final String VOTING_SESSION_ALREADY_OPEN = "A voting session is already open for this agenda";
    public static final String VOTING_SESSION_NOT_FOUND = "Voting session not found";
    public static final String VOTING_SESSION_NOT_OPEN = "Voting session is not open";
    public static final String VOTING_SESSION_EXPIRED = "Voting session has expired";
    public static final String ASSOCIATE_ALREADY_VOTED = "Associate has already voted on this agenda";
    public static final String ASSOCIATE_NOT_ELIGIBLE = "Associate is not eligible to vote";
    public static final String ASSOCIATE_NOT_BE_CREATED = "Associate could not be created or retrieved";
}