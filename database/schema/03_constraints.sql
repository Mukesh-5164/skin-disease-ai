-- Confidence Score
ALTER TABLE predictions
ADD CONSTRAINT chk_confidence_score
CHECK (
    confidence_score >= 0
    AND confidence_score <= 1
);

-- Lesion Count
ALTER TABLE predictions
ADD CONSTRAINT chk_lesion_count
CHECK (
    lesion_count >= 0
);

-- Severity Level
ALTER TABLE predictions
ADD CONSTRAINT chk_severity_level
CHECK (
    severity_level IN (
        'Mild',
        'Moderate',
        'Severe',
        'Very Severe'
    )
);

-- Visit Status
ALTER TABLE patient_visits
ADD CONSTRAINT chk_visit_status
CHECK (
    visit_status IN (
        'UPLOADED',
        'PROCESSING',
        'COMPLETED',
        'FAILED'
    )
);

-- Image Status
ALTER TABLE visit_images
ADD CONSTRAINT chk_image_status
CHECK (
    image_status IN (
        'UPLOADED',
        'VALIDATED',
        'REJECTED'
    )
);

-- Image Quality Status
ALTER TABLE image_quality_reports
ADD CONSTRAINT chk_image_quality_status
CHECK (
    image_quality_status IN (
        'PASSED',
        'FAILED'
    )
);

-- Prediction Status
ALTER TABLE predictions
ADD CONSTRAINT chk_prediction_status
CHECK (
    prediction_status IN (
        'SUCCESS',
        'FAILED',
        'PROCESSING'
    )
);

ALTER TABLE users
ADD CONSTRAINT chk_age_range
CHECK (
    age >= 1 AND age <= 100
);

ALTER TABLE users
ADD CONSTRAINT chk_gender_value
CHECK (
    gender IN ('Male', 'Female', 'Other')
);