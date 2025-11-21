package com.spring.KnowlyWithRag.service;


import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    private final int CHUNK_SIZE=800;

    public List<String> chunk(String text){
        List<String > chunks= new ArrayList<>();
        if(text==null){
            return chunks;
        }
        text=text.trim();

        int i=0;
        while(i<text.length()){
            int end= Math.min(text.length(), i+CHUNK_SIZE);
            chunks.add(text.substring(i,end).trim());
            i=end;


        }
        return chunks;
    }
}
