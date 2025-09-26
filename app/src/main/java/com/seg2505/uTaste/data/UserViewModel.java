// UserViewModel.java
package com.seg2505.uTaste.data;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

public class UserViewModel extends AndroidViewModel {
    private UserRepository userRepository;
    private final MutableLiveData<Integer> _userIdLiveData = new MutableLiveData<>();
    public LiveData<User> userLiveData;

    public UserViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        // https://developer.android.com/topic/libraries/architecture/livedata
        // When _userIdLiveData changes, switchMap will trigger a new fetch from the repository
        userLiveData = Transformations.switchMap(_userIdLiveData, userId -> {
            if (userId == null || userId == 0) {
                return new MutableLiveData<>(null);
            }

            return userRepository.getUserById(userId);

        });
    }

    public void setUserIdToObserve(int uid) {
        if (uid != 0 && (_userIdLiveData.getValue() == null || _userIdLiveData.getValue() != uid)) {
            _userIdLiveData.setValue(uid);
            Log.i("UserViewModel", "Set user ID to observe: " + uid);
        }else{
            Log.e("UserViewModel", "Failed to set user ID to observe: " + uid);
        }
    }

    public void updateUser(User updatedUser) {
        if (updatedUser != null && updatedUser.getUid() != 0) {
            userRepository.update(updatedUser);

            Log.i("UserViewModel", "Update request sent for user: " + updatedUser.getEmail());
        } else {
            Log.w("UserViewModel", "Attempted to update a null user or user with no ID.");
        }
    }

    public void update(){
        User updatedUser = userLiveData.getValue();

        if (updatedUser != null && updatedUser.getUid() != 0) {
            userRepository.update(updatedUser);

            Log.i("UserViewModel", "Update request sent for user: " + updatedUser.getEmail());
        } else {
            Log.w("UserViewModel", "Attempted to update a null user or user with no ID.");
        }
    }

}
