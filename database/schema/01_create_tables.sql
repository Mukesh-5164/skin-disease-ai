CREATE EXTENSION IF NOT EXISTS "postgis";
CREATE TABLE users (

    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    full_name TEXT NOT NULL,

    email TEXT UNIQUE NOT NULL,

    password TEXT NOT NULL,

    age INTEGER,

    gender TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE patient_visits (

    visit_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    visit_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    visit_status TEXT DEFAULT 'UPLOADED',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_patient_visit_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE

);

CREATE TABLE visit_images (

    image_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    visit_id UUID NOT NULL,

    image_type TEXT NOT NULL,

    image_url TEXT NOT NULL,

    image_status TEXT DEFAULT 'UPLOADED',

    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_visit_images_visit
        FOREIGN KEY (visit_id)
        REFERENCES patient_visits(visit_id)
        ON DELETE CASCADE

);

CREATE TABLE image_quality_reports (

    quality_report_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    image_id UUID NOT NULL UNIQUE,

    image_quality_status TEXT NOT NULL,

    blur_score NUMERIC,

    lighting_score NUMERIC,

    is_face_detected BOOLEAN DEFAULT FALSE,

    is_face_aligned BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_quality_image
        FOREIGN KEY (image_id)
        REFERENCES visit_images(image_id)
        ON DELETE CASCADE

);

CREATE TABLE predictions (

    prediction_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    image_id UUID NOT NULL UNIQUE,

    disease_name TEXT NOT NULL,

    severity_level TEXT NOT NULL,

    lesion_count INTEGER NOT NULL,

    confidence_score NUMERIC(4,3) NOT NULL,

    prediction_status TEXT DEFAULT 'SUCCESS',

    grad_cam_image_url TEXT,

    model_id UUID,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_prediction_image
        FOREIGN KEY (image_id)
        REFERENCES visit_images(image_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_prediction_model
        FOREIGN KEY (model_id)
        REFERENCES model_metadata(model_id)
);

CREATE TABLE recommendations (

    recommendation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    prediction_id UUID NOT NULL UNIQUE,

    summary TEXT NOT NULL,

    recommendation_list JSONB NOT NULL,

    doctor_referral BOOLEAN DEFAULT FALSE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_recommendation_prediction
        FOREIGN KEY (prediction_id)
        REFERENCES predictions(prediction_id)
        ON DELETE CASCADE

);

CREATE TABLE model_metadata (

    model_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    model_name TEXT NOT NULL,

    model_version TEXT NOT NULL,

    framework TEXT NOT NULL,

    dataset_name TEXT NOT NULL,

    accuracy NUMERIC(5,2),

    precision_score NUMERIC(5,2),

    recall_score NUMERIC(5,2),

    f1_score NUMERIC(5,2),

    trained_date TIMESTAMP,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP

);