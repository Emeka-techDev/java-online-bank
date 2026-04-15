package com.emeka.java_online_bank.service.impl;

import com.emeka.java_online_bank.dto.Response.EmailDetails;

public interface EmailService {
    void sendEmailAlert(EmailDetails emailDetails);
    void sendEmailWithAttachment(EmailDetails emailDetails);

}
