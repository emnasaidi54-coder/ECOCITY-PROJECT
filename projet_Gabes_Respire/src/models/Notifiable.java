package models;

import models.TacheDeDouis.Notification;

public interface Notifiable {
    void recevoirNotification(Notification notification);
}