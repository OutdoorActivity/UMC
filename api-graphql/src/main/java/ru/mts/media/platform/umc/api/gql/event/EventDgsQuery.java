package ru.mts.media.platform.umc.api.gql.event;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import lombok.RequiredArgsConstructor;
import org.dataloader.DataLoader;
import ru.mts.media.platform.umc.domain.event.EventSot;
import ru.mts.media.platform.umc.domain.gql.types.Event;
import ru.mts.media.platform.umc.domain.gql.types.Venue;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@DgsComponent
@RequiredArgsConstructor
public class EventDgsQuery {
    private final EventSot sot;

    @DgsQuery
    public List<Event> events(@InputArgument Optional<Integer> limit) {
        var events = sot.getAllEvents();
        return events.stream()
                .limit(limit.orElse(50))
                .toList();
    }

    @DgsData(parentType = "Event", field = "venue")
    public CompletableFuture<Venue> venue(DgsDataFetchingEnvironment dfe) {
        Event event = dfe.getSource();
        String venueId = event.getVenueId();
        if (venueId == null) {
            return CompletableFuture.completedFuture(null);
        }
        DataLoader<String, Venue> dataLoader = dfe.getDataLoader("venues");
        return dataLoader.load(venueId);
    }
}
