-- Users
CREATE INDEX idx_users_email
ON users(email);

-- Patient Visits
CREATE INDEX idx_patient_visits_user
ON patient_visits(user_id);

CREATE INDEX idx_patient_visits_date
ON patient_visits(visit_date);

-- Visit Images
CREATE INDEX idx_visit_images_visit
ON visit_images(visit_id);

-- Predictions
CREATE INDEX idx_predictions_image
ON predictions(image_id);

-- Recommendations
CREATE INDEX idx_recommendations_prediction
ON recommendations(prediction_id);