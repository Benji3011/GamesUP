package com.gamesup.mapper;

import com.gamesup.dto.request.PublisherRequest;
import com.gamesup.dto.response.PublisherResponse;
import com.gamesup.entity.Publisher;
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
public class PublisherMapperImpl implements PublisherMapper {

    @Override
    public PublisherResponse toResponse(Publisher publisher) {
        if ( publisher == null ) {
            return null;
        }

        PublisherResponse.PublisherResponseBuilder publisherResponse = PublisherResponse.builder();

        publisherResponse.id( publisher.getId() );
        publisherResponse.name( publisher.getName() );
        publisherResponse.country( publisher.getCountry() );
        publisherResponse.foundedYear( publisher.getFoundedYear() );

        publisherResponse.gameCount( publisher.getGames() != null ? publisher.getGames().size() : 0 );

        return publisherResponse.build();
    }

    @Override
    public List<PublisherResponse> toResponseList(List<Publisher> publishers) {
        if ( publishers == null ) {
            return null;
        }

        List<PublisherResponse> list = new ArrayList<PublisherResponse>( publishers.size() );
        for ( Publisher publisher : publishers ) {
            list.add( toResponse( publisher ) );
        }

        return list;
    }

    @Override
    public Publisher toEntity(PublisherRequest request) {
        if ( request == null ) {
            return null;
        }

        Publisher.PublisherBuilder publisher = Publisher.builder();

        publisher.name( request.getName() );
        publisher.country( request.getCountry() );
        publisher.foundedYear( request.getFoundedYear() );

        return publisher.build();
    }
}
