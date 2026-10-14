/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface TotpSecondFactorRequest {

    code?: string;
}

export function instanceOfTotpSecondFactorRequest(value: object): value is TotpSecondFactorRequest {
    const v = value as Record<string, unknown>;
    return true;
}

export function TotpSecondFactorRequestFromJSON(json: any): TotpSecondFactorRequest {
    return TotpSecondFactorRequestFromJSONTyped(json, false);
}

export function TotpSecondFactorRequestFromJSONTyped(json: any, ignoreDiscriminator: boolean): TotpSecondFactorRequest {
    if (json == null) {
        return json;
    }
    return {

        'code': json['code'] == null ? undefined : json['code'],
    };
}

export function TotpSecondFactorRequestToJSON(json: any): TotpSecondFactorRequest {
    return TotpSecondFactorRequestToJSONTyped(json, false);
}

export function TotpSecondFactorRequestToJSONTyped(value?: TotpSecondFactorRequest | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'code': value['code'],
    };
}
