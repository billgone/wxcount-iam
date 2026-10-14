/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface CsrfToken {

    headerName?: string;

    parameterName?: string;

    token?: string;
}

export function instanceOfCsrfToken(value: object): value is CsrfToken {
    const v = value as Record<string, unknown>;
    return true;
}

export function CsrfTokenFromJSON(json: any): CsrfToken {
    return CsrfTokenFromJSONTyped(json, false);
}

export function CsrfTokenFromJSONTyped(json: any, ignoreDiscriminator: boolean): CsrfToken {
    if (json == null) {
        return json;
    }
    return {

        'headerName': json['headerName'] == null ? undefined : json['headerName'],
        'parameterName': json['parameterName'] == null ? undefined : json['parameterName'],
        'token': json['token'] == null ? undefined : json['token'],
    };
}

export function CsrfTokenToJSON(json: any): CsrfToken {
    return CsrfTokenToJSONTyped(json, false);
}

export function CsrfTokenToJSONTyped(value?: CsrfToken | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'headerName': value['headerName'],
        'parameterName': value['parameterName'],
        'token': value['token'],
    };
}
