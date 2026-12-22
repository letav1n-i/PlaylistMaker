package com.example.playlistmaker.domain.search.impl

import com.example.playlistmaker.domain.search.TracksInteractor
import com.example.playlistmaker.domain.search.TracksRepository
import java.util.concurrent.ExecutorService
import java.util.concurrent.Future

class TracksInteractorImpl(
    private val repository: TracksRepository,
    private val executor: ExecutorService
) : TracksInteractor {
    private var searchTask: Future<*>? = null

    override fun searchTracks(query: String, consumer: TracksInteractor.TracksConsumer) {
        cancelSearch()
        searchTask = executor.submit {
            val result = repository.searchTracks(query)
            if (!Thread.currentThread().isInterrupted) {
                consumer.consume(result)
            }
        }
    }

    override fun cancelSearch() {
        searchTask?.cancel(true)
        searchTask = null
        repository.cancelSearch()
    }

    override fun release() {
        cancelSearch()
        executor.shutdownNow()
    }
}
