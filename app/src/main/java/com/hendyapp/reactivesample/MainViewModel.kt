package com.hendyapp.reactivesample

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers
import io.reactivex.rxjava3.core.Observable
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.schedulers.Schedulers
import io.reactivex.rxjava3.subjects.BehaviorSubject
import io.reactivex.rxjava3.subjects.PublishSubject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainViewModel: ViewModel() {
    private val disposables = CompositeDisposable()

    private val _placeList: BehaviorSubject<List<String>> = BehaviorSubject.create()
    val placeList: Observable<List<String>> = _placeList
    private val _textFieldValue: BehaviorSubject<String> = BehaviorSubject.create()
    val textFieldValue: Observable<String> = _textFieldValue
    private val _searchResultValue: PublishSubject<String> = PublishSubject.create()
    val searchResultValue: Observable<String> = _searchResultValue
    private val _searchResultShown: BehaviorSubject<Boolean> = BehaviorSubject.create()
    val searchResultShown: Observable<Boolean> = _searchResultShown
    private val _isMinimum3WordFilter: BehaviorSubject<Boolean> = BehaviorSubject.create()
    val isMinimum3WordFilter: Observable<Boolean> = _isMinimum3WordFilter

    private val places: Observable<String>

    init {
        places = getLargePlacesObservable().sorted()
        val disposableText = _textFieldValue
            .debounce(500, TimeUnit.MILLISECONDS)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { updatedPlace ->
                    filterJob(updatedPlace, _isMinimum3WordFilter.value ?: false)
                },
                { error ->
                    Log.e("error_type", error.stackTraceToString())
                }
            )
        disposables.add(disposableText)
        val disposableToggle = _isMinimum3WordFilter
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { checked ->
                    filterJob(_textFieldValue.value.orEmpty(), checked)
                },
                { error ->
                    Log.e("error_toggle", error.stackTraceToString())
                }
            )
        disposables.add(disposableToggle)
        var dismissSearchResultJob: Job? = null
        val disposableSearchShown = _searchResultShown
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { shown ->
                    dismissSearchResultJob?.cancel()
                    dismissSearchResultJob = viewModelScope.launch {
                        delay(3000)
                        if(shown) _searchResultShown.onNext(shown.not())
                    }
                },
                { error ->
                    Log.e("error_toggle", error.stackTraceToString())
                }
            )
        disposables.add(disposableSearchShown)
    }

    private fun filterJob(updatedPlace: String, min3WordFilterOn: Boolean) {
        if((updatedPlace.length < 3).and(min3WordFilterOn)) {
            _placeList.onNext(emptyList())
            return
        }
        /*
        if(updatedPlace.isBlank()) {
            _placeList.onNext(emptyList())
            return
        }
         */
        val disposableSingle = places
            .filter { place -> updatedPlace.isBlank().or(
                place.contains(updatedPlace, true)) }
            .toList()
            .subscribeOn(Schedulers.computation())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { filteredPlaces ->
                    _placeList.onNext(filteredPlaces)
                },
                { error ->
                    Log.e("error_filter", error.stackTraceToString())
                }
            )
        disposables.add(disposableSingle)
    }

    fun updateTextFieldValue(text: String) {
        _textFieldValue.onNext(text)
    }

    fun updateMinimum3WordFilter(checked: Boolean) {
        _isMinimum3WordFilter.onNext(checked)
    }

    fun updateSearchResultValue(textNotFound: String, textFound: String, isResultsEmpty: Boolean) = viewModelScope.launch {
        _searchResultValue.onNext(
            if(isResultsEmpty) textNotFound
            else textFound
        )
        _searchResultShown.onNext(true)
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear() // Prevent memory leaks
    }
}