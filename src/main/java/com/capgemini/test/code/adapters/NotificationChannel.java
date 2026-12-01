package com.capgemini.test.code.adapters;

import com.capgemini.test.code.domain.UserRole;

/**
 * Patron Strategy implementado por cada mecanismo de notificaciones de 
 * para cada rol en especifico
 */
public interface NotificationChannel {
  UserRole role();
  void send(String email, String phone, String message);
}
