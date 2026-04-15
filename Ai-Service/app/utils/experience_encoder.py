import pandas as pd 

"""
Encode an experience column (junior / mid / senior / lead) to integers (0 / 1 / 2 / 3).
Unknown or missing values are mapped to 0 (treated as junior level).

Parameters
    df  : pd.DataFrame  — the input dataset
    col : str           — name of the experience column (default: 'experience')
 
Returns
    pd.DataFrame with the encoded column (original df is not mutated).

"""

#Mapping dictionary
EXPERIENCE_MAP = {
    'junior': 0,
    'mid':    1,
    'senior': 2,
    'lead':   3,
}

def experience_encoder(df: pd.DataFrame, col:str='experience') -> pd.DataFrame:
    # Work on a copy so the original DataFrame is never modified in place
    df = df.copy()

    df[col]=(
        df[col].str.strip() # remove accidental leading/trailing spaces
        .str.lower()        # normalise case: 'Junior' → 'junior'
        .map(EXPERIENCE_MAP)  # .map() replaces each value using the dictionary.
        .fillna(0)            # Values NOT found in the dict become NaN automatically.
        .astype(int)         # .fillna(0) then converts those NaN → 0  (unknown → junior)
    )

    return df 

#test

if __name__ == '__main__':
    sample = pd.DataFrame({
        'name':       ['Alice', 'Bob', 'Carol', 'Dave', 'Eve'],
        'experience': ['junior', 'Mid', 'SENIOR', 'lead', 'unknown'],
    })
 
    print("Before encoding:")
    print(sample)
 
    encoded = experience_encoder(sample)
 
    print("\nAfter encoding:")
    print(encoded)
