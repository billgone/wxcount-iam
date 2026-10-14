/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface PingResponse {

    pong?: boolean;

    revision?: string;
}

export function instanceOfPingResponse(value: object): value is PingResponse {
    const v = value as Record<string, unknown>;
    return true;
}

export function PingResponseFromJSON(json: any): PingResponse {
    return PingResponseFromJSONTyped(json, false);
}

export function PingResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): PingResponse {
    if (json == null) {
        return json;
    }
    return {

        'pong': json['pong'] == null ? undefined : json['pong'],
        'revision': json['revision'] == null ? undefined : json['revision'],
    };
}

export function PingResponseToJSON(json: any): PingResponse {
    return PingResponseToJSONTyped(json, false);
}

export function PingResponseToJSONTyped(value?: PingResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'pong': value['pong'],
        'revision': value['revision'],
    };
}
