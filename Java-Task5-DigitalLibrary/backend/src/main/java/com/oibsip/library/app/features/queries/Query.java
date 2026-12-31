package com.oibsip.library.app.features.queries;

public record Query(long id, String memberName, String memberEmail, String subject, String message, String createdOn) {}
