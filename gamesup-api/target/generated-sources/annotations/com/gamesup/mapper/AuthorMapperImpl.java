package com.gamesup.mapper;

import com.gamesup.dto.request.AuthorRequest;
import com.gamesup.dto.response.AuthorResponse;
import com.gamesup.entity.Author;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-26T02:59:26+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Ubuntu)"
)
@Component
public class AuthorMapperImpl implements AuthorMapper {

    @Override
    public AuthorResponse toResponse(Author author) {
        if ( author == null ) {
            return null;
        }

        AuthorResponse.AuthorResponseBuilder authorResponse = AuthorResponse.builder();

        authorResponse.id( author.getId() );
        authorResponse.name( author.getName() );
        authorResponse.biography( author.getBiography() );

        authorResponse.gameCount( author.getGames() != null ? author.getGames().size() : 0 );

        return authorResponse.build();
    }

    @Override
    public List<AuthorResponse> toResponseList(List<Author> authors) {
        if ( authors == null ) {
            return null;
        }

        List<AuthorResponse> list = new ArrayList<AuthorResponse>( authors.size() );
        for ( Author author : authors ) {
            list.add( toResponse( author ) );
        }

        return list;
    }

    @Override
    public Author toEntity(AuthorRequest request) {
        if ( request == null ) {
            return null;
        }

        Author.AuthorBuilder author = Author.builder();

        author.name( request.getName() );
        author.biography( request.getBiography() );

        return author.build();
    }
}
