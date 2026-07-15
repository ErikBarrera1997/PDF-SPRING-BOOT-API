package com.api.pdfapi.services;

import com.api.pdfapi.entities.PdfEntity;
import com.mongodb.client.gridfs.model.GridFSFile;

import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class PdfService {

    @Autowired
    private GridFsTemplate gridFsTemplate;

    @Autowired
    private GridFsOperations gridFsOperations;

    @Autowired
    private MongoTemplate mongoTemplate;

    public InputStream getPdfStreamById(String id) throws IOException {
        GridFSFile file = gridFsTemplate.findOne(
            new Query(
                Criteria.where("_id").is(new ObjectId(id))
            )
        );

        if (file == null) {
            return null;
        }

        GridFsResource resource = gridFsOperations.getResource(file);
        return resource.getInputStream();
    }

    public String getPdfFilenameById(String id) throws IOException {
        GridFSFile file = gridFsTemplate.findOne(
            new Query(
                Criteria.where("_id").is(new ObjectId(id))
            )
        );

        if (file == null) {
            return null;
        }

        return file.getFilename();
    }

    public List<PdfEntity> search(String queryText) {
        queryText = queryText.trim();
        Query query = new Query();

        query.addCriteria(new Criteria().orOperator(
            Criteria.where("filename").regex(queryText, "i"),
            Criteria.where("metadata.name").regex(queryText, "i"),
            Criteria.where("metadata.author").regex(queryText, "i")
        ));

        return mongoTemplate.find(query, PdfEntity.class, "fs.files");
    }

    public List<PdfEntity> getAllPdfs() {
        return mongoTemplate.findAll(PdfEntity.class, "fs.files");
    }
}
