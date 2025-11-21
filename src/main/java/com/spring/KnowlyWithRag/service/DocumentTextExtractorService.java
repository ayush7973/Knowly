package com.spring.KnowlyWithRag.service;


import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Service
public class DocumentTextExtractorService {

    private final Tika tika= new Tika();
    public String extractText(InputStream in ) throws Exception{
        return tika.parseToString(in);
    }

}
