package shop.user;

/** The signed-in person, as read from the session token. */
record Caller(long id, String email, Role role) {}
