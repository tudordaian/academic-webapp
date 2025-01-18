import React, { useState } from "react";

const EvaluationForm: React.FC<{ evaluations: { [key: string]: number }, onSave: (evaluations: { [key: string]: number }) => void }> = ({ evaluations, onSave }) => {
    const [localEvaluations, setLocalEvaluations] = useState<{ [key: string]: number }>(evaluations || {});
    const [tempTitle, setTempTitle] = useState<{ [key: string]: string }>({});
    const [error, setError] = useState<string | null>(null);

    const handleChangeValue = (key: string, value: number) => {
        setLocalEvaluations({
            ...localEvaluations,
            [key]: isNaN(value) ? 0 : value
        });
    };

    const handleChangeTitle = (oldKey: string, newKey: string) => {
        setTempTitle({
            ...tempTitle,
            [oldKey]: newKey
        });
    };

    const handleBlurTitle = (oldKey: string) => {
        const newKey = tempTitle[oldKey];
        if (newKey && newKey !== oldKey) {
            const { [oldKey]: value, ...rest } = localEvaluations;
            setLocalEvaluations({
                ...rest,
                [newKey]: value
            });
            setTempTitle((prev) => {
                const { [oldKey]: _, ...rest } = prev;
                return rest;
            });
        }
    };

    const handleAddEvaluation = () => {
        const newKey = ``;
        setLocalEvaluations({
            ...localEvaluations,
            [newKey]: 0
        });
    };

    const handleRemoveEvaluation = (key: string) => {
        const { [key]: _, ...rest } = localEvaluations;
        setLocalEvaluations(rest);
    };

    const handleSave = () => {
        const total = Object.values(localEvaluations).reduce((acc, curr) => acc + curr, 0);
        if (total > 100) {
            setError("The total value of evaluations must not exceed 100.");
        } else {
            setError(null);
            onSave(localEvaluations);
        }
    };

    return (
        <div>
            {localEvaluations && Object.keys(localEvaluations).map((key) => (
                <div key={key}>
                    <input
                        type="text"
                        value={tempTitle[key] || key}
                        onChange={(e) => handleChangeTitle(key, e.target.value)}
                        onBlur={() => handleBlurTitle(key)}
                    />
                    <input
                        type="number"
                        value={localEvaluations[key]}
                        onChange={(e) => handleChangeValue(key, parseInt(e.target.value) || 0)}
                    />
                    <button onClick={() => handleRemoveEvaluation(key)}>Remove</button>
                </div>
            ))}
            <button onClick={handleAddEvaluation}>Add Evaluation</button>
            <button onClick={handleSave}>Save</button>
            {error && <p style={{ color: 'red' }}>{error}</p>}
        </div>
    );
};

export default EvaluationForm;