/* tslint:disable */
/* eslint-disable */

import { mapValues } from '../runtime';

export interface KbRootBootstrapPrimaryTeamResponse {

    primaryTeamId: string;
}

export function instanceOfKbRootBootstrapPrimaryTeamResponse(value: object): value is KbRootBootstrapPrimaryTeamResponse {
    const v = value as Record<string, unknown>;
    if (!('primaryTeamId' in value) || v['primaryTeamId'] === undefined) return false;
    return true;
}

export function KbRootBootstrapPrimaryTeamResponseFromJSON(json: any): KbRootBootstrapPrimaryTeamResponse {
    return KbRootBootstrapPrimaryTeamResponseFromJSONTyped(json, false);
}

export function KbRootBootstrapPrimaryTeamResponseFromJSONTyped(json: any, ignoreDiscriminator: boolean): KbRootBootstrapPrimaryTeamResponse {
    if (json == null) {
        return json;
    }
    return {

        'primaryTeamId': json['primaryTeamId'],
    };
}

export function KbRootBootstrapPrimaryTeamResponseToJSON(json: any): KbRootBootstrapPrimaryTeamResponse {
    return KbRootBootstrapPrimaryTeamResponseToJSONTyped(json, false);
}

export function KbRootBootstrapPrimaryTeamResponseToJSONTyped(value?: KbRootBootstrapPrimaryTeamResponse | null, ignoreDiscriminator: boolean = false): any {
    if (value == null) {
        return value;
    }

    return {

        'primaryTeamId': value['primaryTeamId'],
    };
}
