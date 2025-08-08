package ru.mts.media.platform.umc.api.gql.event;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsDataLoader;
import lombok.AllArgsConstructor;
import org.dataloader.BatchLoaderWithContext;
import ru.mts.media.platform.umc.domain.event.EventSot;
import ru.mts.media.platform.umc.domain.gql.types.Event;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@DgsComponent
@AllArgsConstructor
public class EventDataLoader {
    private final EventSot sot;

    @DgsDataLoader(name = "eventsByVenue")
    public BatchLoaderWithContext<String, List<Event>> eventsByVenueBatchLoader() {
        return (venueIds, env) -> CompletableFuture.supplyAsync(() -> {

            Map<String, List<Event>> eventsMap = sot.getLastEventsByVenueIds(venueIds);
            return venueIds.stream()
                    .map(id -> eventsMap.getOrDefault(id, List.of()))
                    .collect(Collectors.toList());
        });
    }
}
