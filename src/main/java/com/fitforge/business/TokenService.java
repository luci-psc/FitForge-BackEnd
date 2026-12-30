package com.fitforge.business;

import com.fitforge.business.dto.retrieve.LoginResponse;
import com.fitforge.domain.people.Person;

public interface TokenService {

    /** Issues a signed access token that identifies the person by id. */
    LoginResponse issue(Person person);
}
